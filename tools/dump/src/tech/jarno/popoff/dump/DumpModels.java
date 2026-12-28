package tech.jarno.popoff.dump;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.LayerDefinitions;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Writes every model layer of the game and the installed mods, with all its parts and cubes, to a JSON file, together
 * with a list of all living things. Then it closes the game. See tools/README.md.
 */
public class DumpModels implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        Thread thread = new Thread(() -> {
            try {
                while (Minecraft.getInstance() == null) {
                    Thread.sleep(200);
                }
                // The game runs this when it's done starting, so after every mod registered its models
                Minecraft.getInstance().execute(DumpModels::dump);
            } catch (InterruptedException e) {
                throw new IllegalStateException(e);
            }
        }, "Dump models");
        thread.setDaemon(true);
        thread.start();
    }

    private static void dump() {
        try {
            JsonObject layers = new JsonObject();
            for (Map.Entry<?, LayerDefinition> layer : LayerDefinitions.createRoots().entrySet()) {
                layers.add(layer.getKey().toString(), part(layer.getValue().bakeRoot()));
            }
            JsonArray mobs = new JsonArray();
            BuiltInRegistries.ENTITY_TYPE.stream().filter(DefaultAttributes::hasSupplier)
                    .map(type -> BuiltInRegistries.ENTITY_TYPE.getKey(type).toString()).sorted().forEach(mobs::add);
            JsonObject out = new JsonObject();
            out.add("mobs", mobs);
            out.add("layers", layers);
            Files.writeString(Path.of(System.getProperty("popoff.dump")), new Gson().toJson(out));
            System.out.println("Dumped " + layers.size() + " layers and " + mobs.size() + " mobs");
            Runtime.getRuntime().halt(0);
        } catch (Exception e) {
            e.printStackTrace();
            Runtime.getRuntime().halt(1);
        }
    }

    private static Object get(Object from, String name) throws ReflectiveOperationException {
        Field field = from.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(from);
    }

    private static JsonObject part(ModelPart part) throws ReflectiveOperationException {
        JsonArray pose = new JsonArray();
        for (float value : new float[]{part.x, part.y, part.z, part.xRot, part.yRot, part.zRot, part.xScale}) {
            pose.add(Math.round(value * 1000) / 1000.0);
        }
        JsonArray cubes = new JsonArray();
        for (Object item : (List<?>) get(part, "cubes")) {
            ModelPart.Cube cube = (ModelPart.Cube) item;
            JsonArray corners = new JsonArray();
            for (float value : new float[]{cube.minX, cube.minY, cube.minZ, cube.maxX, cube.maxY, cube.maxZ}) {
                corners.add(value);
            }
            cubes.add(corners);
        }
        JsonObject children = new JsonObject();
        for (Map.Entry<?, ?> child : ((Map<?, ?>) get(part, "children")).entrySet()) {
            children.add((String) child.getKey(), part((ModelPart) child.getValue()));
        }
        JsonObject out = new JsonObject();
        out.add("pose", pose);
        out.add("cubes", cubes);
        out.add("children", children);
        return out;
    }
}
