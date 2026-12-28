package tech.jarno.popoff.client;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import tech.jarno.popoff.head.HeadDefinition;

public class MobHeadRenderState extends BlockEntityRenderState {
    public HeadDefinition head;
    public float degrees;
    public boolean wall;
}
