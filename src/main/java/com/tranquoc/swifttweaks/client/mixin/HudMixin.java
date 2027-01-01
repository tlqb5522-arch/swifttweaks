package com.tranquoc.swifttweaks.client.mixin;

import com.tranquoc.swifttweaks.client.FoodHints;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudMixin {
	@Inject(method = "extractFood", at = @At("HEAD"))
	private void swifttweaks$behindFood(GuiGraphicsExtractor graphics, Player player, int y, int right, CallbackInfo ci) {
		FoodHints.behindFood(graphics, player, y, right);
	}

	@Inject(method = "extractFood", at = @At("TAIL"))
	private void swifttweaks$overFood(GuiGraphicsExtractor graphics, Player player, int y, int right, CallbackInfo ci) {
		FoodHints.overFood(graphics, player, y, right);
	}

	@Inject(method = "extractHearts", at = @At("TAIL"))
	private void swifttweaks$overHearts(GuiGraphicsExtractor graphics, Player player, int left, int y, int rowHeight, int bouncing, float maxHealth, int health, int oldHealth, int absorption, boolean blink, CallbackInfo ci) {
		FoodHints.overHearts(graphics, player, left, y, rowHeight, maxHealth, health);
	}
}
