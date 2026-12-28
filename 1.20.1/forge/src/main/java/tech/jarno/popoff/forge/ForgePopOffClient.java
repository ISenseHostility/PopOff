package tech.jarno.popoff.forge;

import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import tech.jarno.popoff.client.MobHeadRenderer;
import tech.jarno.popoff.content.PopOffContent;

final class ForgePopOffClient {

    private ForgePopOffClient() {
    }

    static void init(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) ->
                event.registerBlockEntityRenderer(PopOffContent.blockEntityType(), MobHeadRenderer::new));
    }
}
