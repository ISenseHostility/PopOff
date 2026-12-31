package tech.jarno.popoff.compat;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.PushReaction;
import tech.jarno.popoff.PopOff;

import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.function.Predicate;

/** What the shared code needs, but Minecraft does differently in every version. This is the one for 1.21.1. */
public final class Compat {

    private Compat() {
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(PopOff.MOD_ID, path);
    }

    public static String entityId(EntityType<?> type) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
    }

    public static Component entityName(String id) {
        // The registry answers with a pig when it doesn't know the mob
        return hasEntity(id) ? BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(id)).getDescription() : Component.literal(id);
    }

    public static boolean hasEntity(String id) {
        return BuiltInRegistries.ENTITY_TYPE.containsKey(ResourceLocation.parse(id));
    }

    public static Item item(String id) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
    }

    public static BlockBehaviour.Properties blockProperties(String id) {
        return BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.CUSTOM_HEAD).strength(1).pushReaction(PushReaction.DESTROY);
    }

    public static Item.Properties itemProperties(String id) {
        return new Item.Properties().rarity(Rarity.UNCOMMON);
    }

    public static void equipFromDispenser(Item item) {
        DispenserBlock.registerBehavior(item, ArmorItem.DISPENSE_ITEM_BEHAVIOR);
    }

    public static boolean mobsDropLoot(LivingEntity mob) {
        return mob.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT);
    }

    public static int lootingLevel(LivingEntity killer) {
        return EnchantmentHelper.getEnchantmentLevel(killer.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.LOOTING), killer);
    }

    public static void dropItem(LivingEntity mob, ItemStack stack) {
        mob.spawnAtLocation(stack);
    }

    /** Drops the item when the game is done with everything that happens right now, like an explosion of the mob itself. */
    public static void dropItemLater(LivingEntity mob, ItemStack stack) {
        MinecraftServer server = mob.level().getServer();
        if (server != null) {
            server.tell(new TickTask(server.getTickCount(), () -> dropItem(mob, stack)));
        }
    }

    /** A charged creeper makes only one mob drop its head. Returns whether this creeper still can, and counts it. */
    public static boolean claimHeadDrop(Creeper creeper) {
        if (!creeper.canDropMobsSkull()) {
            return false;
        }
        creeper.increaseDroppedSkulls();
        return true;
    }

    public static Predicate<CommandSourceStack> gameMasters() {
        return source -> source.hasPermission(2);
    }

    public static ArgumentType<ResourceLocation> idArgument() {
        return ResourceLocationArgument.id();
    }

    public static String idArgument(CommandContext<CommandSourceStack> context, String name) {
        return ResourceLocationArgument.getId(context, name).toString();
    }

    public static ArgumentType<Boolean> booleanArgument() {
        return BoolArgumentType.bool();
    }

    public static ArgumentType<Double> numberArgument(double min, double max) {
        return DoubleArgumentType.doubleArg(min, max);
    }

    /** Command suggestions made by the server. */
    public static SuggestionProvider<CommandSourceStack> suggestions(Function<SuggestionsBuilder, CompletableFuture<Suggestions>> suggestions) {
        return (context, builder) -> suggestions.apply(builder);
    }
}
