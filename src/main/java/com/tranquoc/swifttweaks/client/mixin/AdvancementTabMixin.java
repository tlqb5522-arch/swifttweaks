package com.tranquoc.swifttweaks.client.mixin;

import com.tranquoc.swifttweaks.client.AdvancementWindow;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.advancements.AdvancementTab;
import net.minecraft.client.gui.screens.advancements.AdvancementWidget;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AdvancementTab.class)
public abstract class AdvancementTabMixin {
	@Shadow
	private double scrollX;
	@Shadow
	private @Nullable AdvancementWidget hovered;

	@ModifyConstant(method = "*", constant = @Constant(intValue = 234))
	private int swifttweaks$insideWidth(int old) {
		return AdvancementWindow.insideWidth();
	}

	@ModifyConstant(method = "*", constant = @Constant(intValue = 113))
	private int swifttweaks$insideHeight(int old) {
		return AdvancementWindow.insideHeight();
	}

	@ModifyConstant(method = "*", constant = @Constant(intValue = 117))
	private int swifttweaks$middleX(int old) {
		return AdvancementWindow.insideWidth() / 2;
	}

	@ModifyConstant(method = "*", constant = @Constant(intValue = 56))
	private int swifttweaks$middleY(int old) {
		return AdvancementWindow.insideHeight() / 2;
	}

	// Số ô nền 16 × 16 cần lát.
	@ModifyConstant(method = "extractContents", constant = @Constant(intValue = 15))
	private int swifttweaks$tilesAcross(int old) {
		return AdvancementWindow.insideWidth() / 16 + 1;
	}

	@ModifyConstant(method = "extractContents", constant = @Constant(intValue = 8))
	private int swifttweaks$tilesDown(int old) {
		return AdvancementWindow.insideHeight() / 16 + 1;
	}

	@Inject(method = "extractTooltips", at = @At("TAIL"))
	private void swifttweaks$criteria(GuiGraphicsExtractor graphics, int x, int y, CallbackInfo ci) {
		if (hovered != null && AdvancementWindow.grown()) {
			AdvancementProgress progress = ((AdvancementWidgetAccessor) hovered).swifttweaks$progress();
			if (progress != null) {
				boolean onRight = Mth.floor(scrollX) + hovered.getX() < AdvancementWindow.insideWidth() / 2;
				graphics.nextStratum();
				AdvancementWindow.criteria(graphics, progress, onRight);
			}
		}
	}
}
