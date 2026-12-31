package tech.jarno.popoff.compat;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.gamerules.GameRules;
import tech.jarno.popoff.PopOff;
import tech.jarno.popoff.mixin.CreeperAccessor;

import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.function.Predicate;

/** What the shared code needs, but Minecraft does differently in every version. This is the one for 26.x. */
public final class Compat {

    private Compat() {
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(PopOff.MOD_ID, path);
    }

    public static String entityId(EntityType<?> type) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
    }

    public static Component entityName(String id) {
        // The registry answers with a pig when it doesn't know the mob
        return hasEntity(id) ? BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.parse(id)).getDescription() : Component.literal(id);
    }

    public static boolean hasEntity(String id) {
        return BuiltInRegistries.ENTITY_TYPE.containsKey(Identifier.parse(id));
    }

    public static Item item(String id) {
        return BuiltInRegistries.ITEM.getValue(Identifier.parse(id));
    }

    public static BlockBehaviour.Properties blockProperties(String id) {
        return BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, id(id)))
                .instrument(NoteBlockInstrument.CUSTOM_HEAD).strength(1).pushReaction(PushCompat.BREAK);
    }

    public static Item.Properties itemProperties(String id) {
        return DispenserCompat.equip(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(id))).useBlockDescriptionPrefix()
                .rarity(Rarity.UNCOMMON).equippableUnswappable(EquipmentSlot.HEAD));
    }

    public static void equipFromDispenser(Item item) {
        // Comes with the item properties here
    }

    public static boolean mobsDropLoot(LivingEntity mob) {
        return mob.level() instanceof ServerLevel level && level.getGameRules().get(GameRules.MOB_DROPS);
    }

    public static int lootingLevel(LivingEntity killer) {
        return EnchantmentHelper.getEnchantmentLevel(killer.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING), killer);
    }

    public static void dropItem(LivingEntity mob, ItemStack stack) {
        if (mob.level() instanceof ServerLevel level) {
            mob.spawnAtLocation(level, stack);
        }
    }

    /** Drops the item when the game is done with everything that happens right now, like an explosion of the mob itself. */
    public static void dropItemLater(LivingEntity mob, ItemStack stack) {
        MinecraftServer server = mob.level().getServer();
        if (server != null) {
            server.schedule(new TickTask(server.getTickCount(), () -> dropItem(mob, stack)));
        }
    }

    /** A charged creeper makes only one mob drop its head. Returns whether this creeper still can, and counts it. */
    public static boolean claimHeadDrop(Creeper creeper) {
        CreeperAccessor accessor = (CreeperAccessor) creeper;
        if (accessor.popoff$droppedSkulls()) {
            return false;
        }
        accessor.popoff$setDroppedSkulls(true);
        return true;
    }

    public static Predicate<CommandSourceStack> gameMasters() {
        return Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER));
    }

    public static ArgumentType<Identifier> idArgument() {
        return IdentifierArgument.id();
    }

    public static String idArgument(CommandContext<CommandSourceStack> context, String name) {
        return IdentifierArgument.getId(context, name).toString();
    }

    public static ArgumentType<Boolean> booleanArgument() {
        return CommandCompat.booleanArgument();
    }

    public static ArgumentType<Double> numberArgument(double min, double max) {
        return CommandCompat.numberArgument(min, max);
    }

    /** Command suggestions made by the server. */
    public static SuggestionProvider<CommandSourceStack> suggestions(Function<SuggestionsBuilder, CompletableFuture<Suggestions>> suggestions) {
        return CommandCompat.suggestions(suggestions);
    }
}
