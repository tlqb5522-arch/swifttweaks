package com.tranquoc.swifttweaks.client.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tranquoc.swifttweaks.client.HudSaver;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.render.GuiRenderer;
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

	// Cuối khung hình là lúc dọn ảnh vật phẩm; ImmediatelyFast còn xóa hẳn ảnh các món có hình động (đồ phù phép, đuốc...).
	// Bản đang giữ còn dùng các ảnh đó, nên việc dọn lùi tới lúc bỏ bản cũ.
	@WrapWithCondition(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/GuiRenderer;endFrame()V"))
	private boolean swifttweaks$keepItems(GuiRenderer renderer) {
		return !HudSaver.kept();
	}
}
