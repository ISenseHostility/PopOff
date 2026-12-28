package tech.jarno.popoff.content;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import tech.jarno.popoff.PopOff;
import tech.jarno.popoff.compat.Compat;
import tech.jarno.popoff.head.HeadDefinition;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * Every block and item of the mod. The loaders call the register methods when their registries are open, with something
 * that registers the object under {@code popoff:<name>}.
 */
public final class PopOffContent {

    /** The mobs of this version and of the installed mods. */
    private static final List<HeadDefinition> SORTED = PopOff.heads().values().stream().sorted(HeadDefinition.ORDER).toList();

    private static final Map<String, MobHeadBlock> BLOCKS = new LinkedHashMap<>();
    private static final Map<String, MobHeadItem> ITEMS = new LinkedHashMap<>();
    private static BlockEntityType<MobHeadBlockEntity> blockEntityType;

    private PopOffContent() {
    }

    public static void registerBlocks(BiConsumer<String, Block> registry) {
        for (HeadDefinition head : SORTED) {
            if (head.vanilla() == null) {
                MobHeadBlock block = new MobHeadBlock(head, Compat.blockProperties(head.id()));
                BLOCKS.put(head.id(), block);
                registry.accept(head.id(), block);
            }
        }
    }

    public static void registerItems(BiConsumer<String, Item> registry) {
        BLOCKS.forEach((id, block) -> {
            MobHeadItem item = new MobHeadItem(block, Compat.itemProperties(id));
            ITEMS.put(id, item);
            registry.accept(id, item);
        });
    }

    public static void registerBlockEntities(BiConsumer<String, BlockEntityType<?>> registry) {
        blockEntityType = PopOff.platform().blockEntityType(MobHeadBlockEntity::new, BLOCKS.values().toArray(Block[]::new));
        registry.accept("mob_head", blockEntityType);
    }

    public static void registerCreativeTabs(BiConsumer<String, CreativeModeTab> registry) {
        registry.accept("heads", PopOff.platform().fillCreativeTab(PopOffContent::creativeTabItems)
                .title(Component.translatable("itemGroup.popoff.heads"))
                .icon(() -> new ItemStack(ITEMS.get("cow_head")))
                .build());
    }

    /** Leaves out mobs and heads that are missing in the version of another mod that is installed. */
    private static List<Item> creativeTabItems() {
        return SORTED.stream().filter(head -> Compat.hasEntity(head.entityId())).map(HeadDefinition::itemId).distinct().map(Compat::item)
                .filter(item -> item != Items.AIR).toList();
    }

    /** Call this when all items are registered. */
    public static void registerDispenserBehaviour() {
        ITEMS.values().forEach(Compat::equipFromDispenser);
    }

    public static BlockEntityType<MobHeadBlockEntity> blockEntityType() {
        return blockEntityType;
    }
}
