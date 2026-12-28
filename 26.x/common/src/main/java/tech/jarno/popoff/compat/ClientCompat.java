package tech.jarno.popoff.compat;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.Identifier;

/** Like {@link Compat}, for code that only runs on the client. */
public final class ClientCompat {

    private ClientCompat() {
    }

    /** @param layer like {@code cow#main} */
    public static ModelLayerLocation modelLayer(String layer) {
        String[] parts = layer.split("#");
        return new ModelLayerLocation(Identifier.withDefaultNamespace(parts[0]), parts[1]);
    }

    public static Identifier texture(String path) {
        return Identifier.withDefaultNamespace(path);
    }
}
