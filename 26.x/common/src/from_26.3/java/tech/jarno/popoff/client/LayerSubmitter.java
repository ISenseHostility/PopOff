package tech.jarno.popoff.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.util.Unit;
import org.jspecify.annotations.Nullable;

final class LayerSubmitter {

    private LayerSubmitter() {
    }

    static void submit(HeadLayerModel model, PoseStack pose, SubmitNodeCollector collector, int order, int light, int overlay, int outline,
                       @Nullable CrumblingOverlay breaking) {
        collector.order(order).submitModel(model, Unit.INSTANCE, pose, model.headRenderType(), model.light(light), overlay, model.colour(), null, outline);
        if (breaking != null) {
            collector.order(order + 1).submitCrumblingOverlay(model, Unit.INSTANCE, pose, model.headRenderType(), light, overlay, -1, breaking);
        }
    }
}
