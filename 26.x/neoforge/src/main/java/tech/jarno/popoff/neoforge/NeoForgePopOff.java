package tech.jarno.popoff.neoforge;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import tech.jarno.popoff.PopOff;
import tech.jarno.popoff.PopOffCommand;
import tech.jarno.popoff.compat.Compat;
import tech.jarno.popoff.content.PopOffContent;
import tech.jarno.popoff.platform.Platform;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Supplier;

@Mod(PopOff.MOD_ID)
public class NeoForgePopOff implements Platform {

    public NeoForgePopOff(IEventBus modBus) {
        PopOff.init(this);
        modBus.addListener(NeoForgePopOff::register);
        modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(PopOffContent::registerDispenserBehaviour));
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> PopOffCommand.register(event.getDispatcher()));
        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            NeoForgePopOffClient.init(modBus);
        }
    }

    private static void register(RegisterEvent event) {
        event.register(Registries.BLOCK, helper -> PopOffContent.registerBlocks((name, block) -> helper.register(Compat.id(name), block)));
        event.register(Registries.ITEM, helper -> PopOffContent.registerItems((name, item) -> helper.register(Compat.id(name), item)));
        event.register(Registries.BLOCK_ENTITY_TYPE, helper -> PopOffContent.registerBlockEntities((name, type) -> helper.register(Compat.id(name), type)));
        event.register(Registries.CREATIVE_MODE_TAB, helper -> PopOffContent.registerCreativeTabs((name, tab) -> helper.register(Compat.id(name), tab)));
    }

    @Override
    public Path configFolder() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public boolean isModLoaded(String mod) {
        return ModList.get().isLoaded(mod);
    }

    @Override
    public <T extends BlockEntity> BlockEntityType<T> blockEntityType(BiFunction<BlockPos, BlockState, T> factory, Block[] blocks) {
        return new BlockEntityType<>(factory::apply, Set.of(blocks));
    }

    @Override
    public CreativeModeTab.Builder fillCreativeTab(Supplier<List<Item>> items) {
        return CreativeModeTab.builder().displayItems((parameters, output) -> items.get().forEach(output::accept));
    }
}
