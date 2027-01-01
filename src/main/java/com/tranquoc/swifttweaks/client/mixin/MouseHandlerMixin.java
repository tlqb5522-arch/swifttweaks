package com.tranquoc.swifttweaks.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tranquoc.swifttweaks.client.Zoom;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
	// Nhìn gần bao nhiêu lần thì chuột chậm lại bấy nhiêu, ngắm không bị giật.
	@WrapOperation(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
	private void swifttweaks$steadyZoom(LocalPlayer player, double x, double y, Operation<Void> original) {
		original.call(player, x / Zoom.factor(), y / Zoom.factor());
	}

	@Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
	private void swifttweaks$scrollZoom(long handle, double x, double y, CallbackInfo ci) {
		if (Zoom.scroll(y)) {
			ci.cancel();
		}
	}
}
