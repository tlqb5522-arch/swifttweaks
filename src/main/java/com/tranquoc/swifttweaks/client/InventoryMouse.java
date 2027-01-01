package com.tranquoc.swifttweaks.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.tranquoc.swifttweaks.Feature;
import com.tranquoc.swifttweaks.client.mixin.AbstractContainerScreenAccessor;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

// Chuột trong túi và rương:
// - Giữ chuột phải kéo qua các ô: mỗi lần vào một ô thả một món, qua lại nhiều lần được.
// - Giữ Shift + chuột trái kéo qua các ô: chuyển hết sang bên kia.
// - Cầm một chồng lên rồi kéo qua các ô cùng loại: gom lại.
// - Lăn chuột trên một ô: xuống thì đưa từng món sang bên kia, lên thì lấy từng món về.
final class InventoryMouse {
	// Số nút trong lệnh bấm ô, khác số nút của chuột.
	private static final int LEFT = 0;
	private static final int RIGHT = 1;
	private static final int SIZE = 16;

	private final AbstractContainerScreen<?> screen;
	private final LocalPlayer player;
	private @Nullable Slot last;
	private boolean gathering;
	private boolean dropping;
	private boolean leftFirst;
	private double scrolled;

	private InventoryMouse(AbstractContainerScreen<?> screen, LocalPlayer player) {
		this.screen = screen;
		this.player = player;
	}

	static void register() {
		ScreenEvents.AFTER_INIT.register((minecraft, screen, width, height) -> {
			// Túi Sáng tạo có luật bấm riêng, để nguyên.
			if (!(screen instanceof AbstractContainerScreen<?> container) || screen instanceof CreativeModeInventoryScreen || minecraft.player == null) {
				return;
			}
			InventoryMouse mouse = new InventoryMouse(container, minecraft.player);
			ScreenMouseEvents.beforeMouseClick(screen).register((shown, event) -> mouse.press(event));
			ScreenMouseEvents.beforeMouseDrag(screen).register((shown, event, x, y) -> mouse.drag(event));
			ScreenMouseEvents.beforeMouseRelease(screen).register((shown, event) -> mouse.release());
			ScreenMouseEvents.allowMouseScroll(screen).register((shown, x, y, sideways, amount) -> !mouse.scroll(x, y, amount));
		});
	}

	private ItemStack carried() {
		return screen.getMenu().getCarried();
	}

	private @Nullable Slot slotAt(double x, double y) {
		AbstractContainerScreenAccessor place = (AbstractContainerScreenAccessor) screen;
		double left = x - place.swifttweaks$left();
		double top = y - place.swifttweaks$top();
		for (Slot slot : screen.getMenu().slots) {
			if (slot.isActive() && left >= slot.x - 1 && left < slot.x + SIZE + 1 && top >= slot.y - 1 && top < slot.y + SIZE + 1) {
				return slot;
			}
		}
		return null;
	}

	private void click(Slot slot, int button, ContainerInput input) {
		Minecraft.getInstance().gameMode.handleContainerInput(screen.getMenu().containerId, slot.index, button, input, player);
	}

	private void press(MouseButtonEvent event) {
		boolean on = Feature.INVENTORY_MOUSE.on();
		last = slotAt(event.x(), event.y());
		gathering = on && event.button() == InputConstants.MOUSE_BUTTON_LEFT && carried().isEmpty();
		dropping = on && event.button() == InputConstants.MOUSE_BUTTON_RIGHT && !carried().isEmpty() && !(carried().getItem() instanceof BundleItem);
		leftFirst = false;
	}

	private void release() {
		gathering = false;
		dropping = false;
		last = null;
	}

	private void drag(MouseButtonEvent event) {
		Slot slot = slotAt(event.x(), event.y());
		if (slot == last) {
			return;
		}
		Slot from = last;
		last = slot;
		if (dropping && event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
			if (!leftFirst) {
				// Rời ô đầu tiên: từ đây mình thả thay, cách chia đều của game nghỉ.
				leftFirst = true;
				AbstractContainerScreenAccessor access = (AbstractContainerScreenAccessor) screen;
				access.swifttweaks$setQuickCrafting(false);
				access.swifttweaks$setSkipNextRelease(true);
				dropOne(from);
			}
			dropOne(slot);
		} else if (gathering && event.button() == InputConstants.MOUSE_BUTTON_LEFT && slot != null && slot.hasItem() && slot.mayPickup(player)) {
			if (event.hasShiftDown()) {
				if (carried().isEmpty() || ItemStack.isSameItemSameComponents(carried(), slot.getItem())) {
					click(slot, LEFT, ContainerInput.QUICK_MOVE);
				}
			} else if (!carried().isEmpty() && ItemStack.isSameItemSameComponents(carried(), slot.getItem())
					&& carried().getCount() + slot.getItem().getCount() <= carried().getMaxStackSize()) {
				click(slot, LEFT, ContainerInput.PICKUP);
				if (slot.mayPlace(slot.getItem()) && carried().isEmpty()) {
					click(slot, LEFT, ContainerInput.PICKUP); // lần đầu đặt xuống, lần này nhấc cả chồng
				}
			}
		}
	}

	private void dropOne(@Nullable Slot slot) {
		if (slot != null && !carried().isEmpty() && accepts(slot, carried())) {
			click(slot, RIGHT, ContainerInput.PICKUP);
		}
	}

	private static boolean accepts(Slot slot, ItemStack stack) {
		return slot.mayPlace(stack) && (!slot.hasItem() || ItemStack.isSameItemSameComponents(slot.getItem(), stack) && slot.getItem().getCount() < slot.getMaxStackSize(stack));
	}

	private boolean scroll(double x, double y, double amount) {
		Slot slot = Feature.INVENTORY_MOUSE.on() ? slotAt(x, y) : null;
		// Túi đồ (bundle): lăn chuột là chọn món bên trong, việc của game.
		if (slot == null || !slot.hasItem() || !carried().isEmpty() || slot.getItem().getItem() instanceof BundleItem || !slot.mayPickup(player)) {
			scrolled = 0.0;
			return false;
		}
		if (scrolled * amount < 0.0) {
			scrolled = 0.0;
		}
		scrolled += amount;
		int times = (int) scrolled;
		scrolled -= times;
		for (int i = 0; i < Math.min(Math.abs(times), 64) && slot.hasItem(); i++) {
			boolean moved = times < 0 ? push(slot) : pull(slot);
			if (!moved) {
				break;
			}
		}
		return true;
	}

	// Các ô "bên kia": rương với túi, hoặc túi với thanh công cụ khi chỉ mở túi. Ô cùng loại xếp trước ô trống.
	private List<Slot> otherSide(Slot slot) {
		boolean onlyInventory = screen.getMenu() instanceof InventoryMenu;
		List<Slot> found = new ArrayList<>();
		for (Slot other : screen.getMenu().slots) {
			if (other == slot || !other.isActive() || other.isFake()) {
				continue;
			}
			boolean mine = other.container instanceof Inventory;
			boolean across = onlyInventory && slot.container instanceof Inventory
					? mine && main(other) && main(slot) && Inventory.isHotbarSlot(other.getContainerSlot()) != Inventory.isHotbarSlot(slot.getContainerSlot())
					: mine != slot.container instanceof Inventory && (!mine || main(other));
			if (across) {
				found.add(other);
			}
		}
		return found;
	}

	private static boolean main(Slot slot) {
		return slot.getContainerSlot() < Inventory.INVENTORY_SIZE;
	}

	private boolean push(Slot slot) {
		ItemStack stack = slot.getItem();
		// Ô thành phẩm: lấy trọn một mẻ, không để lại được.
		boolean result = !slot.mayPlace(stack);
		Slot target = null;
		for (Slot other : otherSide(slot)) {
			if (accepts(other, stack) && (!result || !other.hasItem() || other.getItem().getCount() + stack.getCount() <= other.getMaxStackSize(stack))
					&& (target == null || !target.hasItem() && other.hasItem())) {
				target = other;
			}
		}
		if (target == null) {
			return false;
		}
		click(slot, LEFT, ContainerInput.PICKUP);
		if (carried().isEmpty()) {
			return false;
		}
		click(target, result ? LEFT : RIGHT, ContainerInput.PICKUP);
		if (!carried().isEmpty() && !result) {
			click(slot, LEFT, ContainerInput.PICKUP);
		}
		return true;
	}

	private boolean pull(Slot slot) {
		if (!accepts(slot, slot.getItem())) {
			return false;
		}
		List<Slot> others = otherSide(slot);
		for (int i = others.size() - 1; i >= 0; i--) {
			Slot source = others.get(i);
			if (source.hasItem() && source.mayPickup(player) && source.mayPlace(source.getItem()) && ItemStack.isSameItemSameComponents(source.getItem(), slot.getItem())) {
				click(source, LEFT, ContainerInput.PICKUP);
				click(slot, RIGHT, ContainerInput.PICKUP);
				if (!carried().isEmpty()) {
					click(source, LEFT, ContainerInput.PICKUP);
				}
				return true;
			}
		}
		return false;
	}
}
