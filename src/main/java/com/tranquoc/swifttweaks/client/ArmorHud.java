package com.tranquoc.swifttweaks.client;

import com.tranquoc.swifttweaks.Feature;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

// Bốn món giáp đang mặc, nằm bên trái thanh công cụ. Món còn dưới 10% độ bền thì ô nhấp nháy đỏ.
final class ArmorHud {
	private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
	private static final int CELL = 18;

	private ArmorHud() {}

	static void draw(GuiGraphicsExtractor graphics) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (!Feature.ARMOR_HUD.on() || player == null || player.isSpectator()) {
			return;
		}
		List<ItemStack> worn = new ArrayList<>();
		for (EquipmentSlot slot : SLOTS) {
			ItemStack stack = player.getItemBySlot(slot);
			if (!stack.isEmpty()) {
				worn.add(stack);
			}
		}
		if (worn.isEmpty()) {
			return;
		}
		int right = graphics.guiWidth() / 2 - 91 - 29 - 4; // chừa ô tay trái
		int columns = right >= worn.size() * CELL + 2 ? worn.size() : 2; // màn hình hẹp: xếp hai cột
		int rows = (worn.size() + columns - 1) / columns;
		for (int i = 0; i < worn.size(); i++) {
			ItemStack stack = worn.get(i);
			int x = right - columns * CELL + (i % columns) * CELL;
			int y = graphics.guiHeight() - 2 - rows * CELL + (i / columns) * CELL;
			boolean low = Durability.shows(stack) && Durability.left(stack) * 10 < stack.getMaxDamage();
			graphics.fill(x, y, x + CELL - 1, y + CELL - 1, low && Util.getMillis() / 400 % 2 == 0 ? 0xA0C02020 : 0x60000000);
			graphics.item(stack, x + 1, y + 1);
			graphics.itemDecorations(mc.font, stack, x + 1, y + 1);
		}
	}
}
