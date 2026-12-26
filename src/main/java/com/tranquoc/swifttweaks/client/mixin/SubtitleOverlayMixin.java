package com.tranquoc.swifttweaks.client.mixin;

import com.tranquoc.swifttweaks.client.Subtitles;
import net.minecraft.client.gui.components.SubtitleOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(SubtitleOverlay.class)
abstract class SubtitleOverlayMixin {
	// (x, y) là tâm của từng dòng phụ đề. Không có cũng không sao, nên không bắt buộc.
	@ModifyArg(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lorg/joml/Matrix3x2fStack;translate(FF)Lorg/joml/Matrix3x2f;"), index = 1, require = 0)
	private float swifttweaks$aboveHunger(float x, float y) {
		return y - Subtitles.lift(x);
	}
}
