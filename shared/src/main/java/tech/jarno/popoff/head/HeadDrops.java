package tech.jarno.popoff.head;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import tech.jarno.popoff.PopOff;
import tech.jarno.popoff.compat.Compat;
import tech.jarno.popoff.config.PopOffConfig;

/** Decides whether a head pops off. */
public final class HeadDrops {

    /** How far away a player can be from a dying ender dragon to get its head: the size of the main island. */
    private static final double DRAGON_RANGE = 192;

    private HeadDrops() {
    }

    /** Called on the server right after a mob dropped its own loot, so never when it doesn't drop any (babies, doMobLoot off). */
    public static void onDeath(LivingEntity mob, DamageSource source, boolean killedByPlayer) {
        String id = Compat.entityId(mob.getType());
        HeadDefinition head = PopOff.heads().get(id);
        if (head == null || mob instanceof EnderDragon) {
            return;
        }
        PopOffConfig config = PopOff.config();
        boolean blownOff = source.getEntity() instanceof Creeper creeper && creeper.isPowered()
                && config.dropsForChargedCreeper(id) && Compat.claimHeadDrop(creeper);
        int looting = source.getEntity() instanceof LivingEntity killer ? Compat.lootingLevel(killer) : 0;
        // Some mobs of other mods die in their own way, and then the game doesn't know who hit them last
        boolean byPlayer = killedByPlayer || source.getEntity() instanceof Player
                || source.getEntity() instanceof TamableAnimal pet && pet.isTame() && Compat.entityId(pet.getType()).equals("minecraft:wolf");
        if (blownOff || mob.getRandom().nextDouble() < config.dropChance(id, looting, byPlayer)) {
            // Empty when this version of another mod doesn't have the item. The game ignores that.
            ItemStack stack = new ItemStack(Compat.item(head.itemId()));
            if (head.late()) {
                Compat.dropItemLater(mob, stack);
            } else {
                Compat.dropItem(mob, stack);
            }
        }
    }

    /**
     * Called when the ender dragon starts to fall apart. It never drops loot like other mobs do, and it dies above the exit
     * portal, where an item would be lost. So its head appears at the feet of the nearest player.
     */
    public static void onDragonDeath(EnderDragon dragon) {
        if (!Compat.mobsDropLoot(dragon)) {
            return;
        }
        String id = Compat.entityId(dragon.getType());
        Player player = dragon.level().getNearestPlayer(dragon, DRAGON_RANGE);
        double chance = PopOff.config().dropChance(id, player == null ? 0 : Compat.lootingLevel(player), player != null);
        if (dragon.getRandom().nextDouble() < chance) {
            LivingEntity at = player == null ? dragon : player;
            ItemEntity item = new ItemEntity(dragon.level(), at.getX(), at.getY(), at.getZ(), new ItemStack(Compat.item(PopOff.heads().get(id).itemId())));
            item.setExtendedLifetime();
            dragon.level().addFreshEntity(item);
        }
    }
}
