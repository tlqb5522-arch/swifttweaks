package com.tranquoc.swifttweaks.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tranquoc.swifttweaks.client.HudSaver;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
	@WrapOperation(method = "extract", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;extractRenderState(Lnet/minecraft/client/DeltaTracker;ZZ)V"))
	private void swifttweaks$reuseHud(Gui gui, DeltaTracker delta, boolean inWorld, boolean resourcesLoaded, Operation<Void> original) {
		if (!HudSaver.reuse(Minecraft.getInstance(), inWorld)) {
			original.call(gui, delta, inWorld, resourcesLoaded);
		}
	}
}
