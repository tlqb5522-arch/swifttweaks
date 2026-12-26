package com.tranquoc.swifttweaks.mixin;

import com.tranquoc.swifttweaks.Feature;
import com.tranquoc.swifttweaks.TweaksConfig;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Đe tốn rất ít kinh nghiệm: một phần mười giá gốc, không tính tiền phạt của những lần sửa trước,
// nhiều nhất anvilMaxLevels cấp, và bỏ mức chặn "Quá đắt!".
@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin {
	@Shadow
	@Final
	private DataSlot cost;

	@Unique
	private ItemStack swifttweaks$slot(int index) {
		return ((AnvilMenu) (Object) this).getSlot(index).getItem();
	}

	// Phù phép cả chồng vật phẩm một lúc thì vẫn bị chặn như game gốc.
	@ModifyConstant(method = "createResult", constant = @Constant(intValue = 40))
	private int swifttweaks$neverTooExpensive(int limit) {
		return Feature.CHEAP_ANVIL.on() && swifttweaks$slot(0).getCount() <= 1 ? Integer.MAX_VALUE : limit;
	}

	@Inject(method = "createResult", at = @At("RETURN"))
	private void swifttweaks$cheap(CallbackInfo ci) {
		if (!Feature.CHEAP_ANVIL.on() || cost.get() <= 0 || swifttweaks$slot(2).isEmpty()) {
			return;
		}
		long penalty = (long) swifttweaks$slot(0).getOrDefault(DataComponents.REPAIR_COST, 0)
				+ swifttweaks$slot(1).getOrDefault(DataComponents.REPAIR_COST, 0);
		cost.set((int) Math.clamp((cost.get() - penalty + 9) / 10, 1, TweaksConfig.anvilMaxLevels));
	}
}
