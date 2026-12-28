package tech.jarno.popoff.client;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Unit;
import tech.jarno.popoff.compat.ClientCompat;
import tech.jarno.popoff.head.HeadDefinition;

/** One layer of a head in the form the game draws models. */
public class HeadLayerModel extends Model<Unit> {

    private final HeadDefinition.Layer definition;
    private final RenderType headRenderType;

    public HeadLayerModel(HeadModel.Layer layer) {
        super(layer.root(), RenderTypes::entityCutout);
        definition = layer.definition();
        headRenderType = renderType(definition);
    }

    /** Heads don't move. The game would put all parts back to how they are on the mob here. */
    @Override
    public void setupAnim(Unit state) {
    }

    public RenderType headRenderType() {
        return headRenderType;
    }

    public int light(int light) {
        return definition.glow() ? LightCoordsUtil.FULL_BRIGHT : light;
    }

    public int colour() {
        return definition.colour();
    }

    private static RenderType renderType(HeadDefinition.Layer layer) {
        Identifier texture = ClientCompat.texture(layer.texture());
        return switch (layer.renderAs()) {
            case cutout -> RenderTypes.entityCutout(texture);
            case translucent -> RenderTypes.entityTranslucent(texture);
            case eyes -> RenderTypes.eyes(texture);
            case emissive -> RenderTypes.entityTranslucentEmissive(texture);
        };
    }
}
