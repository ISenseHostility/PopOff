package tech.jarno.popoff.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import tech.jarno.popoff.compat.ClientCompat;
import tech.jarno.popoff.content.MobHeadBlock;
import tech.jarno.popoff.content.MobHeadBlockEntity;
import tech.jarno.popoff.head.HeadDefinition;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Draws the heads, both as blocks and as items. */
public class MobHeadRenderer implements BlockEntityRenderer<MobHeadBlockEntity> {

    /** The models of the current resource packs. The game makes a new renderer whenever those are reloaded. */
    private static EntityModelSet models;
    private static final Map<HeadDefinition, List<HeadModel.Layer>> HEADS = new HashMap<>();

    public MobHeadRenderer(BlockEntityRendererProvider.Context context) {
        models = context.getModelSet();
        HEADS.clear();
    }

    @Override
    public void render(MobHeadBlockEntity block, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        BlockState state = block.getBlockState();
        if (!(state.getBlock() instanceof MobHeadBlock headBlock)) {
            return;
        }
        HeadDefinition head = headBlock.head();
        pose.pushPose();
        pose.translate(0.5F, 0, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(-RotationSegment.convertToDegrees(state.getValue(MobHeadBlock.ROTATION))));
        if (state.getValue(MobHeadBlock.WALL)) {
            // In the middle of the block, with the back against the wall
            pose.translate(0, (16 - head.size()[1]) / 32, (16 - head.size()[2]) / 32);
        }
        draw(head, pose, buffers, light, overlay);
        pose.popPose();
    }

    /** Draws the item. Like vanilla heads it faces the player, so the south. */
    public static void renderItem(HeadDefinition head, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5F, 0, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(180));
        draw(head, pose, buffers, light, overlay);
        pose.popPose();
    }

    private static void draw(HeadDefinition head, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.scale(-1, -1, 1);
        for (HeadModel.Layer layer : HEADS.computeIfAbsent(head, key -> HeadModel.bake(key, models))) {
            HeadDefinition.Layer definition = layer.definition();
            int colour = definition.colour();
            layer.root().render(pose, buffers.getBuffer(renderType(definition)), definition.glow() ? LightTexture.FULL_BRIGHT : light, overlay,
                    (colour >> 16 & 0xFF) / 255F, (colour >> 8 & 0xFF) / 255F, (colour & 0xFF) / 255F, (colour >>> 24) / 255F);
        }
    }

    private static RenderType renderType(HeadDefinition.Layer layer) {
        ResourceLocation texture = ClientCompat.texture(layer.texture());
        return switch (layer.renderAs()) {
            case cutout -> RenderType.entityCutoutNoCull(texture);
            case translucent -> RenderType.entityTranslucent(texture);
            case eyes -> RenderType.eyes(texture);
            case emissive -> RenderType.entityTranslucentEmissive(texture);
        };
    }
}
