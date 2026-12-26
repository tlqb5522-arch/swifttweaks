package com.tranquoc.swifttweaks.mixin;

import com.tranquoc.swifttweaks.Feature;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FarmlandBlock.class)
public abstract class FarmlandBlockMixin {
	@Inject(method = "turnToBaseBlock", at = @At("HEAD"), cancellable = true)
	private void swifttweaks$notTrampled(@Nullable Entity source, BlockState state, Level level, BlockPos pos, CallbackInfo ci) {
		if (source instanceof LivingEntity && Feature.SAFE_FARMLAND.on()) {
			ci.cancel();
		}
	}
}
