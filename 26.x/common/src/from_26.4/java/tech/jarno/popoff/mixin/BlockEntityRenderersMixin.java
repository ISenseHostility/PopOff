package tech.jarno.popoff.mixin;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.jarno.popoff.client.MobHeadRenderState;
import tech.jarno.popoff.client.MobHeadRenderer;
import tech.jarno.popoff.compat.Compat;
import tech.jarno.popoff.content.MobHeadBlockEntity;

/** Renderers are looked up by the ID of the block entity, so this also works before a loader has registered the block entity itself. */
@Mixin(BlockEntityRenderers.class)
abstract class BlockEntityRenderersMixin {

    @Inject(method = "bootstrap", at = @At("TAIL"))
    private static void popoff$addHeads(WritableRegistry<BlockEntityRendererProvider<?, ?>> registry, CallbackInfo info) {
        BlockEntityRendererProvider<MobHeadBlockEntity, MobHeadRenderState> provider = MobHeadRenderer::new;
        Registry.register(registry, Compat.id("mob_head"), provider);
    }
}
