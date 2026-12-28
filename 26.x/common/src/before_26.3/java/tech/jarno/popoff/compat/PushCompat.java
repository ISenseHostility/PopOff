package tech.jarno.popoff.compat;

import net.minecraft.world.level.material.PushReaction;

final class PushCompat {

    /** A piston breaks the block, and it drops itself. */
    static final PushReaction BREAK = PushReaction.DESTROY;

    private PushCompat() {
    }
}
