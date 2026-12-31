package com.tranquoc.swifttweaks.mixin;

import com.tranquoc.swifttweaks.Grinding;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Hai ô đầu vào của Đá mài.
@Mixin(targets = {"net.minecraft.world.inventory.GrindstoneMenu$2", "net.minecraft.world.inventory.GrindstoneMenu$3"})
public abstract class GrindstoneInputSlotMixin {
	@Inject(method = "mayPlace", at = @At("HEAD"), cancellable = true)
	private void swifttweaks$bookOrShard(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		if (Grinding.accepts(stack)) {
			cir.setReturnValue(true);
		}
	}
}
