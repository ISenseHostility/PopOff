package tech.jarno.popoff.neoforge;

import net.neoforged.bus.api.IEventBus;

final class NeoForgePopOffClient {

    private NeoForgePopOffClient() {
    }

    static void init(IEventBus modBus) {
        // Nothing to do: BlockEntityRenderersMixin adds the renderer on this version
    }
}
