package com.tranquoc.swifttweaks.client.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.tranquoc.swifttweaks.client.AdvancementWindow;
import java.util.Map;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.advancements.AdvancementTab;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AdvancementsScreen.class)
public abstract class AdvancementsScreenMixin extends Screen {
	@Shadow
	private int leftPos;
	@Shadow
	private int topPos;
	@Shadow
	@Final
	private Map<AdvancementHolder, AdvancementTab> tabs;

	private AdvancementsScreenMixin(Component title) {
		super(title);
	}

	@Shadow
	public abstract void onAdvancementsUpdated();

	@Inject(method = "init", at = @At("HEAD"))
	private void swifttweaks$fit(CallbackInfo ci) {
		AdvancementWindow.fit(width, height);
	}

	@Inject(method = "repositionElements", at = @At("HEAD"))
	private void swifttweaks$refit(CallbackInfo ci) {
		if (AdvancementWindow.fit(width, height) && !tabs.isEmpty()) {
			onAdvancementsUpdated();
		}
	}

	@ModifyConstant(method = {"repositionElements", "mouseClicked"}, constant = @Constant(intValue = 252))
	private int swifttweaks$width(int old) {
		return AdvancementWindow.width();
	}

	@ModifyConstant(method = {"repositionElements", "mouseClicked"}, constant = @Constant(intValue = 140))
	private int swifttweaks$height(int old) {
		return AdvancementWindow.height();
	}

	// Khung to thì mình tự vẽ, khung gốc thu về 0.
	@Inject(method = "extractWindow", at = @At("HEAD"))
	private void swifttweaks$frame(CallbackInfo ci, @Local(argsOnly = true) GuiGraphicsExtractor graphics) {
		if (AdvancementWindow.grown()) {
			AdvancementWindow.frame(graphics, leftPos, topPos);
		}
	}

	@ModifyConstant(method = "extractWindow", constant = {@Constant(intValue = 252), @Constant(intValue = 140)})
	private int swifttweaks$noOldFrame(int old) {
		return AdvancementWindow.grown() ? 0 : old;
	}

	@ModifyConstant(method = "extractInside", constant = @Constant(intValue = 234))
	private int swifttweaks$insideWidth(int old) {
		return AdvancementWindow.insideWidth();
	}

	@ModifyConstant(method = "extractInside", constant = @Constant(intValue = 113))
	private int swifttweaks$insideHeight(int old) {
		return AdvancementWindow.insideHeight();
	}

	@ModifyConstant(method = "extractInside", constant = @Constant(intValue = 117))
	private int swifttweaks$middleX(int old) {
		return AdvancementWindow.insideWidth() / 2;
	}

	@ModifyConstant(method = "extractInside", constant = @Constant(intValue = 56))
	private int swifttweaks$middleY(int old) {
		return AdvancementWindow.insideHeight() / 2;
	}
}
