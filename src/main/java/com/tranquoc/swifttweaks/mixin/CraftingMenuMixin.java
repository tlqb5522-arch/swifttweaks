package com.tranquoc.swifttweaks.mixin;

import com.tranquoc.swifttweaks.CraftingGrid;
import com.tranquoc.swifttweaks.CraftingTableEntity;
import com.tranquoc.swifttweaks.Feature;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CraftingMenu.class)
public abstract class CraftingMenuMixin extends AbstractCraftingMenu implements CraftingGrid {
	@Shadow
	@Final
	private Player player;
	@Shadow
	private boolean placingRecipe;
	@Unique
	private @Nullable CraftingTableEntity swifttweaks$table;

	private CraftingMenuMixin(MenuType<?> type, int id, int width, int height) {
		super(type, id, width, height);
	}

	@Override
	public void swifttweaks$use(CraftingTableEntity table) {
		if (!table.claim(this)) {
			return;
		}
		boolean placing = placingRecipe;
		placingRecipe = true; // đặt đủ chín ô rồi mới tìm công thức
		for (int i = 0; i < craftSlots.getContainerSize(); i++) {
			craftSlots.setItem(i, table.items().get(i).copy());
		}
		placingRecipe = placing;
		swifttweaks$table = table;
		slotsChanged(craftSlots);
	}

	@Override
	public List<ItemStack> swifttweaks$items() {
		return craftSlots.getItems();
	}

	@Override
	public boolean swifttweaks$open() {
		return player.containerMenu == this;
	}

	@Override
	public void swifttweaks$empty() {
		craftSlots.clearContent();
		resultSlots.clearContent();
		swifttweaks$table = null;
	}

	@Inject(method = {"slotsChanged", "finishPlacingRecipe"}, at = @At("TAIL"))
	private void swifttweaks$showOnTable(CallbackInfo ci) {
		if (swifttweaks$table != null && !placingRecipe) {
			swifttweaks$table.show(this, resultSlots.getItem(0));
		}
	}

	@Inject(method = "removed", at = @At("HEAD"))
	private void swifttweaks$leaveOnTable(Player player, CallbackInfo ci) {
		CraftingTableEntity table = swifttweaks$table;
		if (table != null) {
			swifttweaks$table = null;
			boolean keep = Feature.CRAFTING_STAYS.on();
			table.close(this, keep);
			if (keep) {
				craftSlots.clearContent(); // đồ đã nằm trên bàn, đừng trả thêm lần nữa
			}
		}
	}
}
