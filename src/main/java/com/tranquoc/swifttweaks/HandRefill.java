package com.tranquoc.swifttweaks;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

// Dùng hết món đang cầm (đặt hết khối, ăn hết, dụng cụ vỡ) thì tự lấy món cùng loại trong túi ra.
// Chỉ khi thống kê "đã dùng" hoặc "đã vỡ" tăng lên, nên vứt đồ hay dọn túi không bị lấy ra lại.
public final class HandRefill {
	private record Held(int slot, ItemStack stack, int used, int broken) {}

	private static final Map<UUID, Held> LAST = new HashMap<>();

	private HandRefill() {}

	static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> server.getPlayerList().getPlayers().forEach(HandRefill::tick));
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> LAST.remove(handler.player.getUUID()));
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> LAST.clear());
	}

	public static void tick(ServerPlayer player) {
		Inventory inventory = player.getInventory();
		ItemStack now = player.getMainHandItem();
		Held last = LAST.get(player.getUUID());
		if (last != null && now.isEmpty() && last.slot == inventory.getSelectedSlot() && Feature.HAND_REFILL.on() && !player.hasInfiniteMaterials()
				&& player.containerMenu == player.inventoryMenu && (used(player, last.stack) > last.used || broken(player, last.stack) > last.broken)) {
			int from = find(inventory, last.stack);
			if (from >= 0) {
				now = inventory.removeItemNoUpdate(from);
				inventory.setItem(last.slot, now);
				inventory.setChanged();
			}
		}
		if (now.isEmpty()) {
			LAST.remove(player.getUUID());
		} else if (last == null || last.slot != inventory.getSelectedSlot() || !ItemStack.matches(last.stack, now)) {
			LAST.put(player.getUUID(), new Held(inventory.getSelectedSlot(), now.copy(), used(player, now), broken(player, now)));
		}
	}

	private static int used(ServerPlayer player, ItemStack stack) {
		return player.getStats().getValue(Stats.ITEM_USED.get(stack.getItem()));
	}

	private static int broken(ServerPlayer player, ItemStack stack) {
		return player.getStats().getValue(Stats.ITEM_BROKEN.get(stack.getItem()));
	}

	// Trong túi trước, thanh công cụ sau. Dụng cụ thì chỉ cần cùng loại; món khác phải giống hệt.
	private static int find(Inventory inventory, ItemStack wanted) {
		int size = Inventory.INVENTORY_SIZE;
		for (int i = 0; i < size; i++) {
			int slot = (i + Inventory.getSelectionSize()) % size;
			ItemStack stack = inventory.getItem(slot);
			if (!stack.isEmpty() && (wanted.isDamageableItem() ? ItemStack.isSameItem(stack, wanted) : ItemStack.isSameItemSameComponents(stack, wanted))) {
				return slot;
			}
		}
		return -1;
	}
}
