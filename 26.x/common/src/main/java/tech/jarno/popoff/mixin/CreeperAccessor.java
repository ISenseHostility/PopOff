package tech.jarno.popoff.mixin;

import net.minecraft.world.entity.monster.Creeper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Creeper.class)
public interface CreeperAccessor {

    @Accessor("droppedSkulls")
    boolean popoff$droppedSkulls();

    @Accessor("droppedSkulls")
    void popoff$setDroppedSkulls(boolean dropped);
}
