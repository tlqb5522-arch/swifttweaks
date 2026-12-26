package com.tranquoc.swifttweaks.client.mc;

import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

// Chỗ khác nhau giữa 26.3 và 26.4 (mỗi nhánh giữ bản riêng, xem .gitattributes).
public final class McHud {
	private McHud() {}

	public static void afterHotbar(Identifier id, Consumer<GuiGraphicsExtractor> draw) {
		HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, id, (graphics, delta) -> draw.accept(graphics));
	}
}
