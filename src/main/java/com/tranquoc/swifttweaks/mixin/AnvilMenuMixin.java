package com.tranquoc.swifttweaks.mixin;

import com.tranquoc.swifttweaks.Feature;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Đe không tốn kinh nghiệm: bỏ mức chặn "Quá đắt!", giá luôn là 0 nên màn hình không hiện dòng giá.
@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin {
	@Shadow
	@Final
	private DataSlot cost;

	@ModifyConstant(method = "createResult", constant = @Constant(intValue = 40))
	private int swifttweaks$neverTooExpensive(int limit) {
		return Feature.FREE_ANVIL.on() ? Integer.MAX_VALUE : limit;
	}

	@Inject(method = "createResult", at = @At("RETURN"))
	private void swifttweaks$free(CallbackInfo ci) {
		if (Feature.FREE_ANVIL.on()) {
			cost.set(0);
		}
	}

	@Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
	private void swifttweaks$takeForFree(Player player, boolean hasItem, CallbackInfoReturnable<Boolean> cir) {
		if (Feature.FREE_ANVIL.on()) {
			cir.setReturnValue(hasItem);
		}
	}
}
