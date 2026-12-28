package tech.jarno.popoff.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.nio.file.Path;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Supplier;

/** What every mod loader does in its own way. */
public interface Platform {

    Path configFolder();

    boolean isModLoaded(String mod);

    <T extends BlockEntity> BlockEntityType<T> blockEntityType(BiFunction<BlockPos, BlockState, T> factory, Block[] blocks);

    /** Starts a creative tab with these items in it. */
    CreativeModeTab.Builder fillCreativeTab(Supplier<List<Item>> items);
}
