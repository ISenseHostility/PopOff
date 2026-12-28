import com.google.gson.*;
import net.minecraft.client.model.geom.LayerDefinitions;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import java.lang.reflect.Field;
import java.nio.file.*;
import java.util.*;

/** Writes every model layer of the game, with all its parts and cubes, to a JSON file. */
public class DumpModels {
    public static void main(String[] args) throws Exception {
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
        JsonObject out = new JsonObject();
        Map<?, LayerDefinition> roots = (Map<?, LayerDefinition>) (Map) LayerDefinitions.createRoots();
        roots.forEach((loc, def) -> {
            try { out.add(loc.toString(), part(def.bakeRoot())); } catch (Exception e) { throw new RuntimeException(e); }
        });
        Files.writeString(Path.of(args[0]), new GsonBuilder().create().toJson(out));
        System.out.println("layers: " + out.size());
        System.exit(0);
    }
    static Object get(Object o, String f) throws Exception { Field x = o.getClass().getDeclaredField(f); x.setAccessible(true); return x.get(o); }
    static JsonObject part(ModelPart p) throws Exception {
        JsonObject o = new JsonObject();
        JsonArray pose = new JsonArray();
        for (float f : new float[]{p.x, p.y, p.z, p.xRot, p.yRot, p.zRot, p.xScale}) pose.add(Math.round(f * 1000) / 1000.0);
        o.add("pose", pose);
        JsonArray cubes = new JsonArray();
        for (Object c : (List<?>) get(p, "cubes")) {
            ModelPart.Cube q = (ModelPart.Cube) c;
            JsonArray a = new JsonArray();
            for (float f : new float[]{q.minX, q.minY, q.minZ, q.maxX, q.maxY, q.maxZ}) a.add(f);
            cubes.add(a);
        }
        o.add("cubes", cubes);
        JsonObject ch = new JsonObject();
        for (Map.Entry<?, ?> e : ((Map<?, ?>) get(p, "children")).entrySet()) ch.add((String) e.getKey(), part((ModelPart) e.getValue()));
        o.add("children", ch);
        return o;
    }
}
