package tech.jarno.popoff.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.jarno.popoff.client.MobHeadRenderer;
import tech.jarno.popoff.content.MobHeadItem;

/** Draws items with a {@code builtin/entity} model. */
@Mixin(BlockEntityWithoutLevelRenderer.class)
abstract class ItemRendererMixin {

    @Inject(method = "renderByItem", at = @At("HEAD"), cancellable = true)
    private void popoff$renderHead(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay, CallbackInfo info) {
        if (stack.getItem() instanceof MobHeadItem item) {
            MobHeadRenderer.renderItem(item.head(), pose, buffers, light, overlay);
            info.cancel();
        }
    }
}
