package tech.jarno.popoff.compat;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;

/** Like {@link Compat}, for code that only runs on the client. */
public final class ClientCompat {

    private ClientCompat() {
    }

    /** @param layer like {@code cow#main} or {@code somemod:crab#main} */
    public static ModelLayerLocation modelLayer(String layer) {
        String[] parts = layer.split("#");
        return new ModelLayerLocation(ResourceLocation.parse(parts[0]), parts[1]);
    }

    public static ResourceLocation texture(String path) {
        return ResourceLocation.parse(path);
    }
}
