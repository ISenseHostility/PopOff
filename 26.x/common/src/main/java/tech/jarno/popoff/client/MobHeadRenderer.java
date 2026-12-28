package tech.jarno.popoff.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;
import tech.jarno.popoff.content.MobHeadBlock;
import tech.jarno.popoff.content.MobHeadBlockEntity;
import tech.jarno.popoff.head.HeadDefinition;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Draws the heads that are placed in the world. */
public class MobHeadRenderer implements BlockEntityRenderer<MobHeadBlockEntity, MobHeadRenderState> {

    private final EntityModelSet models;
    private final Map<HeadDefinition, List<HeadLayerModel>> heads = new HashMap<>();

    public MobHeadRenderer(BlockEntityRendererProvider.Context context) {
        models = context.entityModelSet();
    }

    public static List<HeadLayerModel> bake(HeadDefinition head, EntityModelSet models) {
        return HeadModel.bake(head, models).stream().map(HeadLayerModel::new).toList();
    }

    @Override
    public MobHeadRenderState createRenderState() {
        return new MobHeadRenderState();
    }

    @Override
    public void extractRenderState(MobHeadBlockEntity block, MobHeadRenderState state, float partialTick, Vec3 camera, @Nullable CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(block, state, partialTick, camera, breaking);
        BlockState blockState = block.getBlockState();
        state.head = blockState.getBlock() instanceof MobHeadBlock headBlock ? headBlock.head() : null;
        if (state.head != null) {
            state.degrees = RotationSegment.convertToDegrees(blockState.getValue(MobHeadBlock.ROTATION));
            state.wall = blockState.getValue(MobHeadBlock.WALL);
        }
    }

    @Override
    public void submit(MobHeadRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.head == null) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5F, 0, 0.5F);
        pose.mulPose(new Matrix4f().rotationY(Mth.DEG_TO_RAD * -state.degrees));
        if (state.wall) {
            // In the middle of the block, with the back against the wall
            pose.translate(0, (16 - state.head.size()[1]) / 32, (16 - state.head.size()[2]) / 32);
        }
        pose.scale(-1, -1, 1);
        submit(heads.computeIfAbsent(state.head, head -> bake(head, models)), pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0, state.breakProgress);
        pose.popPose();
    }

    public static void submit(List<HeadLayerModel> layers, PoseStack pose, SubmitNodeCollector collector, int light, int overlay, int outline,
                              @Nullable CrumblingOverlay breaking) {
        for (int i = 0; i < layers.size(); i++) {
            // Only the first layer shows the cracks
            LayerSubmitter.submit(layers.get(i), pose, collector, i, light, overlay, outline, i == 0 ? breaking : null);
        }
    }
}
