package com.tranquoc.swifttweaks.mixin;

import com.tranquoc.swifttweaks.Feature;
import net.minecraft.world.entity.animal.chicken.Chicken;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Chicken.class)
public abstract class ChickenMixin {
	@Shadow
	public int eggTime;

	@Inject(method = "aiStep", at = @At("HEAD"))
	private void swifttweaks$noRandomEggs(CallbackInfo ci) {
		if (Feature.CALM_CHICKENS.on() && eggTime < 100) {
			eggTime = 6000;
		}
	}
}
