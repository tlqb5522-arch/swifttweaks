package com.tranquoc.swifttweaks;

import java.util.List;
import net.minecraft.world.item.ItemStack;

// Ô bày của bảng chế tạo đang mở (gắn vào CraftingMenu).
public interface CraftingGrid {
	void swifttweaks$use(CraftingTableEntity table);

	List<ItemStack> swifttweaks$items();

	boolean swifttweaks$open();

	// Bàn vừa bị phá: đồ đã rơi ra ngoài.
	void swifttweaks$empty();
}
