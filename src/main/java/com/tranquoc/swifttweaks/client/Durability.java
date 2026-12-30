package com.tranquoc.swifttweaks.client;

import com.tranquoc.swifttweaks.Feature;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

// Độ bền còn lại: số nhỏ trên ô vật phẩm và dòng trong chú thích.
public final class Durability {
	// Bi đông của Soulfellow Extras mượn thanh độ bền để đếm ngụm nước, không phải độ bền thật.
	private static boolean isCanteen(ItemStack stack) {
		Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
		return id.getNamespace().equals("soulfellow") && id.getPath().endsWith("canteen"); // mọi bậc: canteen, iron_canteen...
	}

	private Durability() {}

	static boolean shows(ItemStack stack) {
		return stack.isDamageableItem() && !isCanteen(stack);
	}

	static int left(ItemStack stack) {
		return stack.getMaxDamage() - stack.getDamageValue();
	}

	// Vẽ ngay trên thanh độ bền, chữ nhỏ bằng nửa, cùng màu với thanh.
	public static void drawNumber(GuiGraphicsExtractor graphics, Font font, ItemStack stack, int x, int y) {
		if (!Feature.DURABILITY_NUMBERS.on() || !stack.isDamaged() || !shows(stack)) {
			return;
		}
		String text = String.valueOf(left(stack));
		graphics.pose().pushMatrix();
		graphics.pose().translate(x + 15.5F - font.width(text) * 0.5F, y + 8.5F);
		graphics.pose().scale(0.5F, 0.5F);
		graphics.text(font, text, 0, 0, 0xFF000000 | stack.getBarColor(), true);
		graphics.pose().popMatrix();
	}
}
