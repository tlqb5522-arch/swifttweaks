package com.tranquoc.swifttweaks.mixin;

import com.tranquoc.swifttweaks.Feature;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Đinh ba có Loyalty rơi xuống hư không thì quay về, thay vì mất luôn.
@Mixin(ThrownTrident.class)
public abstract class ThrownTridentMixin {
	@Shadow
	@Final
	private static EntityDataAccessor<Byte> ID_LOYALTY;
	@Shadow
	private boolean dealtDamage;

	@Inject(method = "tick", at = @At("HEAD"))
	private void swifttweaks$comeBack(CallbackInfo ci) {
		ThrownTrident self = (ThrownTrident) (Object) this;
		if (!dealtDamage && self.getY() < self.level().getMinY() - 5 && Feature.VOID_TRIDENT.on() && self.getEntityData().get(ID_LOYALTY) > 0) {
			dealtDamage = true;
		}
	}
}
