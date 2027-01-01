package com.tranquoc.swifttweaks;

import com.tranquoc.swifttweaks.mc.SyncedEntity;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

// Chín ô bày trên một Bàn chế tạo. Lúc có người mở thì đồ thật nằm trong bảng của người đó, ở đây chỉ là bản chép để lưu và vẽ;
// mỗi lúc một người dùng, người mở sau thấy bảng trống như bàn thường.
public final class CraftingTableEntity extends SyncedEntity {
	private final NonNullList<ItemStack> items = NonNullList.withSize(9, ItemStack.EMPTY);
	private ItemStack result = ItemStack.EMPTY;
	private @Nullable CraftingGrid user;

	// Chỉ dùng ở máy chơi: hướng bày đồ đang xoay dần về phía người đứng gần.
	public float angle = Float.NaN;
	public long lastFrame;

	public CraftingTableEntity(BlockPos pos, BlockState state) {
		super(CraftingTables.TYPE, pos, state);
	}

	public List<ItemStack> items() {
		return items;
	}

	public ItemStack result() {
		return result;
	}

	public boolean isEmpty() {
		return items.stream().allMatch(ItemStack::isEmpty);
	}

	public boolean claim(CraftingGrid grid) {
		if (user != null && user != grid) {
			if (user.swifttweaks$open()) {
				return false;
			}
			copyFromUser();
		}
		user = grid;
		return true;
	}

	public void show(CraftingGrid grid, ItemStack made) {
		if (user == grid && !isRemoved()) {
			copyFromUser();
			result = made.copy();
			changed();
		}
	}

	// Đóng bảng: đồ ở lại trên bàn, hoặc trả người chơi (keep = false).
	public void close(CraftingGrid grid, boolean keep) {
		if (user == grid) {
			copyFromUser();
			if (!keep) {
				items.clear();
				result = ItemStack.EMPTY;
			}
			user = null;
			changed();
		}
	}

	private void copyFromUser() {
		if (user != null) {
			List<ItemStack> now = user.swifttweaks$items();
			for (int i = 0; i < items.size(); i++) {
				items.set(i, now.get(i).copy());
			}
		}
	}

	private void changed() {
		if (level != null && !isRemoved()) {
			setChanged();
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
		}
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		super.preRemoveSideEffects(pos, state);
		if (level != null && !level.isClientSide()) {
			copyFromUser();
			NonNullList<ItemStack> dropped = NonNullList.withSize(items.size(), ItemStack.EMPTY);
			for (int i = 0; i < items.size(); i++) {
				dropped.set(i, items.get(i));
			}
			items.clear();
			result = ItemStack.EMPTY;
			if (user != null) {
				user.swifttweaks$empty();
				user = null;
			}
			Containers.dropContents(level, pos, dropped);
		}
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		items.clear();
		ContainerHelper.loadAllItems(input, items);
		result = input.read("result", ItemStack.CODEC).orElse(ItemStack.EMPTY);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		copyFromUser();
		ContainerHelper.saveAllItems(output, items);
		if (!result.isEmpty()) {
			output.store("result", ItemStack.CODEC, result);
		}
	}
}
