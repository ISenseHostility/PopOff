package tech.jarno.popoff.forge;

import net.minecraftforge.client.event.EntityRenderersEvent;
import tech.jarno.popoff.client.MobHeadRenderer;
import tech.jarno.popoff.content.PopOffContent;

final class ForgePopOffClient {

    private ForgePopOffClient() {
    }

    static void init() {
        EntityRenderersEvent.RegisterRenderers.BUS.addListener(event ->
                event.registerBlockEntityRenderer(PopOffContent.blockEntityType(), MobHeadRenderer::new));
    }
}
