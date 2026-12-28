package tech.jarno.popoff.content;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import tech.jarno.popoff.compat.Compat;
import tech.jarno.popoff.head.HeadDefinition;

public class MobHeadItem extends BlockItem {

    public MobHeadItem(MobHeadBlock block, Item.Properties properties) {
        super(block, properties);
    }

    public HeadDefinition head() {
        return ((MobHeadBlock) getBlock()).head();
    }

    @Override
    public Component getName(ItemStack stack) {
        return getBlock().getName();
    }

    /** Whether someone wears the head of the mob that is looking for them. Like with vanilla heads, it has a harder time finding them. */
    public static boolean fools(LivingEntity wearer, Entity mob) {
        return mob != null && wearer.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof MobHeadItem item
                && item.head().entityId().equals(Compat.entityId(mob.getType()));
    }
}
