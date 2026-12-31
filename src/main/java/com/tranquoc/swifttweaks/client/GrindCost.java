package com.tranquoc.swifttweaks.client;

import com.tranquoc.swifttweaks.GrindHolder;
import com.tranquoc.swifttweaks.Grinding;
import com.tranquoc.swifttweaks.client.mc.McHud;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.GrindstoneScreen;
import net.minecraft.network.chat.Component;

// Dòng giá ở bảng Đá mài, cùng chỗ và cùng màu với Cái đe.
final class GrindCost {
	private static final int ENOUGH = 0xFF80FF20;
	private static final int SHORT = 0xFFFF6060;
	private static final int WIDTH = 176;
	private static final int HEIGHT = 166;

	private GrindCost() {}

	static void register() {
		ScreenEvents.AFTER_INIT.register((minecraft, screen, width, height) -> {
			if (screen instanceof GrindstoneScreen grindstone) {
				McHud.onScreen(screen, graphics -> draw(minecraft, grindstone, graphics));
			}
		});
	}

	private static void draw(Minecraft minecraft, GrindstoneScreen screen, GuiGraphicsExtractor graphics) {
		Grinding.Job job = ((GrindHolder) screen.getMenu()).swifttweaks$job();
		if (job == null || job.levels() <= 0 || minecraft.player == null) {
			return;
		}
		Component text = Component.translatable("swifttweaks.grind.cost", job.levels());
		int right = (screen.width - WIDTH) / 2 + WIDTH - 8;
		int top = (screen.height - HEIGHT) / 2 + 67;
		int left = right - minecraft.font.width(text) - 2;
		graphics.fill(left - 2, top, right, top + 12, 0x4F000000);
		graphics.text(minecraft.font, text, left, top + 2, job.canPay(minecraft.player) ? ENOUGH : SHORT);
	}
}
