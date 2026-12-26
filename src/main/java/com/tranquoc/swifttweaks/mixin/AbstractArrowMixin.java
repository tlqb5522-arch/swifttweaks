package com.tranquoc.swifttweaks.mixin;

import com.tranquoc.swifttweaks.Feature;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Mũi tên cắm đất mà không nhặt được (của Bộ xương, cung Infinity): 10 giây là biến mất thay vì 60.
@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin {
	@Shadow
	public AbstractArrow.Pickup pickup;
	@Shadow
	private int life;

	@Inject(method = "tickDespawn", at = @At("HEAD"))
	private void swifttweaks$sooner(CallbackInfo ci) {
		if (Feature.ARROW_CLEANUP.on() && pickup != AbstractArrow.Pickup.ALLOWED) {
			life += 5;
		}
	}
}
