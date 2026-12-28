package tech.jarno.popoff.compat;

import net.minecraft.world.item.Item;

final class DispenserCompat {

    private DispenserCompat() {
    }

    /** Lets dispensers put the item on players and mobs. */
    static Item.Properties equip(Item.Properties properties) {
        // They already do this with everything that can be worn
        return properties;
    }
}
