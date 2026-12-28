package tech.jarno.popoff.fabric;

import net.fabricmc.api.ClientModInitializer;

public class FabricPopOffClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // Nothing to do: BlockEntityRenderersMixin adds the renderer on this version
    }
}
