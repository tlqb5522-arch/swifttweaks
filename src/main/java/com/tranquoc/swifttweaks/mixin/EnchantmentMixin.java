package com.tranquoc.swifttweaks.mixin;

import com.tranquoc.swifttweaks.Anvils;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Enchantment.class)
public abstract class EnchantmentMixin {
	@Inject(method = "areCompatible", at = @At("HEAD"), cancellable = true)
	private static void swifttweaks$together(Holder<Enchantment> enchantment, Holder<Enchantment> other, CallbackInfoReturnable<Boolean> cir) {
		if (Anvils.allowTogether(enchantment, other)) {
			cir.setReturnValue(true);
		}
	}
}
