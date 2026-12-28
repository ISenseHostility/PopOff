package tech.jarno.popoff.mixin;

import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.jarno.popoff.head.HeadDrops;

@Mixin(EnderDragon.class)
abstract class EnderDragonMixin {

    @Shadow
    public int dragonDeathTime;

    @Inject(method = "tickDeath", at = @At("HEAD"))
    private void popoff$dropHead(CallbackInfo info) {
        EnderDragon dragon = (EnderDragon) (Object) this;
        if (dragonDeathTime == 0 && !dragon.level().isClientSide()) {
            HeadDrops.onDragonDeath(dragon);
        }
    }
}
