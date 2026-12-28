package tech.jarno.popoff.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import tech.jarno.popoff.client.MobHeadRenderer;
import tech.jarno.popoff.content.PopOffContent;

public class FabricPopOffClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        BlockEntityRenderers.register(PopOffContent.blockEntityType(), MobHeadRenderer::new);
    }
}
