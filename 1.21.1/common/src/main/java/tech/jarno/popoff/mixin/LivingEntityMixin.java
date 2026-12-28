package tech.jarno.popoff.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.jarno.popoff.content.MobHeadItem;
import tech.jarno.popoff.head.HeadDrops;

@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {

    @Shadow
    protected int lastHurtByPlayerTime;

    @Inject(method = "dropAllDeathLoot", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/world/entity/LivingEntity;dropCustomDeathLoot(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;Z)V"))
    private void popoff$dropHead(ServerLevel level, DamageSource source, CallbackInfo info) {
        HeadDrops.onDeath((LivingEntity) (Object) this, source, lastHurtByPlayerTime > 0);
    }

    @Inject(method = "getVisibilityPercent", at = @At("RETURN"), cancellable = true)
    private void popoff$foolMobs(Entity mob, CallbackInfoReturnable<Double> info) {
        if (MobHeadItem.fools((LivingEntity) (Object) this, mob)) {
            info.setReturnValue(info.getReturnValue() * 0.5);
        }
    }
}
