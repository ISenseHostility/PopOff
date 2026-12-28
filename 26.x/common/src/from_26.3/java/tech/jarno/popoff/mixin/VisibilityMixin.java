package tech.jarno.popoff.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.jarno.popoff.content.MobHeadItem;

@Mixin(LivingEntity.class)
abstract class VisibilityMixin {

    @Inject(method = "getVisibilityPercent", at = @At("RETURN"), cancellable = true)
    private void popoff$foolMobs(ServerLevel level, Entity mob, CallbackInfoReturnable<Double> info) {
        if (MobHeadItem.fools((LivingEntity) (Object) this, mob)) {
            info.setReturnValue(info.getReturnValue() * 0.5);
        }
    }
}
