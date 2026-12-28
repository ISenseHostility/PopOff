package tech.jarno.popoff.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.NoteBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.jarno.popoff.content.MobHeadBlock;

/** Note blocks play the sound of the head on top of them. */
@Mixin(NoteBlock.class)
abstract class NoteBlockMixin {

    @Inject(method = "getCustomSoundId", at = @At("HEAD"), cancellable = true)
    private void popoff$headSound(Level level, BlockPos pos, CallbackInfoReturnable<ResourceLocation> info) {
        if (level.getBlockState(pos.above()).getBlock() instanceof MobHeadBlock block) {
            info.setReturnValue(ResourceLocation.withDefaultNamespace(block.head().sound()));
        }
    }
}
