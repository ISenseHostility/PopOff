package tech.jarno.popoff.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.jarno.popoff.head.HeadDrops;

@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {

    @Shadow
    protected int lastHurtByPlayerMemoryTime;

    @Inject(method = "dropAllDeathLoot", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/world/entity/LivingEntity;dropCustomDeathLoot(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;Z)V"))
    private void popoff$dropHead(ServerLevel level, DamageSource source, CallbackInfo info) {
        HeadDrops.onDeath((LivingEntity) (Object) this, source, lastHurtByPlayerMemoryTime > 0);
    }
}
