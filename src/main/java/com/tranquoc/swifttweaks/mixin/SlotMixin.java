package com.tranquoc.swifttweaks.mixin;

import com.tranquoc.swifttweaks.GrindHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Slot.class)
public abstract class SlotMixin {
	@Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
	private void swifttweaks$mustPay(Player player, CallbackInfoReturnable<Boolean> cir) {
		if (this instanceof GrindHolder.ResultSlot result && !result.swifttweaks$canPay(player)) {
			cir.setReturnValue(false);
		}
	}
}
