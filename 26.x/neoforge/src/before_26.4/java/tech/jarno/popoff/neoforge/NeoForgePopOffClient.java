package tech.jarno.popoff.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import tech.jarno.popoff.client.MobHeadRenderer;
import tech.jarno.popoff.content.PopOffContent;

final class NeoForgePopOffClient {

    private NeoForgePopOffClient() {
    }

    static void init(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) ->
                event.registerBlockEntityRenderer(PopOffContent.blockEntityType(), MobHeadRenderer::new));
    }
}
