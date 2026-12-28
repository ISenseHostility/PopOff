package tech.jarno.popoff.content;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Stores nothing; it is only there so the head can be drawn with the mob's own model. */
public class MobHeadBlockEntity extends BlockEntity {

    public MobHeadBlockEntity(BlockPos pos, BlockState state) {
        super(PopOffContent.blockEntityType(), pos, state);
    }
}
