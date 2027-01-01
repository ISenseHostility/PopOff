package tech.jarno.popoff.client;

import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.Direction;
import tech.jarno.popoff.PopOff;
import tech.jarno.popoff.compat.ClientCompat;
import tech.jarno.popoff.head.HeadDefinition;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Cuts the head out of a mob's own model. Together with the mob's own textures that makes every head match the game and
 * the resource packs in use.
 *
 * <p>The result has its feet at the origin and looks to the north, upside down like every entity model.
 */
public final class HeadModel {

    /** One layer, ready to draw. */
    public record Layer(HeadDefinition.Layer definition, ModelPart root) {
    }

    private HeadModel() {
    }

    public static List<Layer> bake(HeadDefinition head, EntityModelSet models) {
        List<Layer> layers = new ArrayList<>();
        for (HeadDefinition.Layer layer : head.layers()) {
            try {
                layers.add(new Layer(layer, bake(head, layer, models)));
            } catch (IllegalArgumentException | NoSuchElementException e) {
                // Another version of the mob's mod can have another model. That must not stop the game.
                PopOff.LOGGER.warn("Can't draw {} of the head of {}: {}", layer.model(), head.entityId(), e.getMessage());
            }
        }
        return layers;
    }

    private static ModelPart bake(HeadDefinition head, HeadDefinition.Layer layer, EntityModelSet models) {
        Map<String, ModelPart> parts = new LinkedHashMap<>();
        if (layer.cross() != null) {
            parts.put("cross", cross(layer.cross()));
        } else {
            ModelPart model = models.bakeLayer(ClientCompat.modelLayer(layer.model()));
            for (String path : layer.parts()) {
                parts.put(path, cutOut(model, path, head.tilt()));
            }
            if (layer.hidden() != null) {
                layer.hidden().forEach(path -> find(model, path).visible = false);
            }
        }
        ModelPart scaled = new ModelPart(List.of(), parts);
        scaled.setPos(head.offset()[0], head.offset()[1], head.offset()[2]);
        scaled.xScale = scaled.zScale = head.scale();
        scaled.yScale = head.scale() * (head.squash() == 0 ? 1 : head.squash());
        ModelPart root = new ModelPart(List.of(), Map.of("head", scaled));
        root.yRot = (float) Math.toRadians(head.turn());
        return root;
    }

    private static ModelPart find(ModelPart model, String path) {
        for (String name : path.split("/")) {
            model = model.getChild(name);
        }
        return model;
    }

    /** Takes a part out of the model, at the same place but without the tilt of the body or neck it is attached to. */
    private static ModelPart cutOut(ModelPart model, String path, float tilt) {
        List<ModelPart> parents = new ArrayList<>();
        ModelPart part = model;
        for (String name : path.split("/")) {
            parents.add(0, part);
            part = part.getChild(name);
        }
        part.xRot = (float) Math.toRadians(tilt);
        for (ModelPart parent : parents.subList(0, parents.size() - 1)) {
            ModelPart copy = new ModelPart(List.of(), Map.of("part", part));
            copy.setPos(parent.x, parent.y, parent.z);
            part = copy;
        }
        return part;
    }

    /** A texture on two crossed planes, like the mushrooms on a mooshroom. */
    private static ModelPart cross(float[] position) {
        Map<String, ModelPart> planes = new LinkedHashMap<>();
        for (int side : new int[]{-1, 1}) {
            ModelPart plane = new ModelPart(List.of(new ModelPart.Cube(0, 0, -8, -16, 0, 16, 16, 0, 0, 0, 0, false, 16, 16, EnumSet.of(Direction.NORTH))), Map.of());
            plane.yRot = (float) Math.toRadians(45 * side);
            planes.put("plane" + side, plane);
        }
        ModelPart cross = new ModelPart(List.of(), planes);
        cross.setPos(position[0], position[1], position[2]);
        cross.xScale = cross.yScale = cross.zScale = 0.75F;
        return cross;
    }
}
