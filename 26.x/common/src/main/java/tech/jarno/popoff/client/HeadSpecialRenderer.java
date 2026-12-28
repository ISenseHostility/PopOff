package tech.jarno.popoff.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3fc;
import tech.jarno.popoff.PopOff;
import tech.jarno.popoff.head.HeadDefinition;

import java.util.List;
import java.util.function.Consumer;

/** Draws the head items. The files in {@code assets/popoff/items} name it {@code popoff:head}. */
public record HeadSpecialRenderer(List<HeadLayerModel> layers) implements NoDataSpecialModelRenderer {

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, int overlay, boolean foil, int outline) {
        pose.pushPose();
        place(pose);
        MobHeadRenderer.submit(layers, pose, collector, light, overlay, outline, null);
        pose.popPose();
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        PoseStack pose = new PoseStack();
        place(pose);
        layers.forEach(layer -> layer.root().getExtentsForGui(pose, output));
    }

    /** On the bottom of the slot, facing the player like vanilla heads. */
    private static void place(PoseStack pose) {
        pose.translate(0.5F, 0, 0.5F);
        pose.mulPose(new Matrix4f().rotationY(Mth.DEG_TO_RAD * 180));
        pose.scale(-1, -1, 1);
    }

    /** @param mob the mob, as in {@code heads.json} */
    public record Unbaked(String mob) implements NoDataSpecialModelRenderer.Unbaked {

        public static final MapCodec<Unbaked> CODEC = Codec.STRING.fieldOf("mob").xmap(Unbaked::new, Unbaked::mob);

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }

        @Override
        public HeadSpecialRenderer bake(SpecialModelRenderer.BakingContext context) {
            HeadDefinition head = PopOff.heads().get(mob.indexOf(':') < 0 ? "minecraft:" + mob : mob);
            if (head == null || head.layers() == null) {
                return null;
            }
            List<HeadLayerModel> layers = MobHeadRenderer.bake(head, context.entityModelSet());
            return layers.isEmpty() ? null : new HeadSpecialRenderer(layers);
        }
    }
}
