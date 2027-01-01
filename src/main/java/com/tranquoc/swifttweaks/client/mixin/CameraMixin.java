package com.tranquoc.swifttweaks.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.tranquoc.swifttweaks.client.Zoom;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Camera.class)
public abstract class CameraMixin {
	@ModifyReturnValue(method = "calculateFov", at = @At("RETURN"))
	private float swifttweaks$zoom(float fov) {
		return fov / Zoom.nextFrame();
	}

	// Tay cầm đồ cũng gần lại, nên không che mất cảnh.
	@ModifyReturnValue(method = "calculateHudFov", at = @At("RETURN"))
	private float swifttweaks$zoomHand(float fov) {
		return fov / Zoom.factor();
	}
}
