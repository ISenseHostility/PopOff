package tech.jarno.popoff.compat;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;

/** The part of the head block that isn't the same in every Minecraft version. */
public abstract class HeadBlockBase extends Block {

    protected HeadBlockBase(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
