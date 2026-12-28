package tech.jarno.popoff.content;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import tech.jarno.popoff.compat.Compat;
import tech.jarno.popoff.compat.HeadBlockBase;
import tech.jarno.popoff.head.HeadDefinition;

import java.util.List;

/** A mob head. Stands on the ground in 16 directions, or hangs on a wall in 4. */
public class MobHeadBlock extends HeadBlockBase implements EntityBlock {

    public static final IntegerProperty ROTATION = BlockStateProperties.ROTATION_16;
    /** Whether the head hangs on a wall. */
    public static final BooleanProperty WALL = BooleanProperty.create("wall");
    private static final int ROTATIONS = 16;

    private final HeadDefinition head;
    private final VoxelShape shape;
    private final VoxelShape[] wallShapes = new VoxelShape[4];

    public MobHeadBlock(HeadDefinition head, Properties properties) {
        super(properties);
        this.head = head;
        float width = Math.min(16, head.size()[0]);
        float height = Math.min(16, head.size()[1]);
        float depth = Math.min(16, head.size()[2]);
        float side = (16 - Math.max(width, depth)) / 2;
        shape = Block.box(side, 0, side, 16 - side, height, 16 - side);
        float x = (16 - width) / 2;
        float y = (16 - height) / 2;
        // In the order of the rotations: north, east, south, west. The back of the head is against the block behind it.
        wallShapes[0] = Block.box(x, y, 16 - depth, 16 - x, y + height, 16);
        wallShapes[1] = Block.box(0, y, x, depth, y + height, 16 - x);
        wallShapes[2] = Block.box(x, y, 0, 16 - x, y + height, depth);
        wallShapes[3] = Block.box(16 - depth, y, x, 16, y + height, 16 - x);
        registerDefaultState(stateDefinition.any().setValue(ROTATION, 0).setValue(WALL, false));
    }

    public HeadDefinition head() {
        return head;
    }

    @Override
    public MutableComponent getName() {
        return Component.translatable(head.isSkull() ? "block.popoff.skull" : "block.popoff.head", Compat.entityName(head.entityId()));
    }

    /**
     * Drops itself, like the loot tables of the vanilla mobs' heads do. The heads of other mods have none, because the game
     * complains about loot tables with items that don't exist, and those heads only exist when their mod is installed.
     */
    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = super.getDrops(state, params);
        return drops.isEmpty() && !head.isVanillaMob() ? List.of(new ItemStack(this)) : drops;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ROTATION, WALL);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        return face.getAxis().isHorizontal()
                ? defaultBlockState().setValue(WALL, true).setValue(ROTATION, RotationSegment.convertToSegment(face.getOpposite()))
                : defaultBlockState().setValue(ROTATION, RotationSegment.convertToSegment(context.getRotation()));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(WALL) ? wallShapes[state.getValue(ROTATION) / 4] : shape;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(ROTATION, rotation.rotate(state.getValue(ROTATION), ROTATIONS));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(ROTATION, mirror.mirror(state.getValue(ROTATION), ROTATIONS));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MobHeadBlockEntity(pos, state);
    }
}
