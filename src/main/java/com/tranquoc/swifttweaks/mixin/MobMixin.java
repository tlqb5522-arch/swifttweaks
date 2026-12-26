package com.tranquoc.swifttweaks.mixin;

import com.tranquoc.swifttweaks.Performance;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class MobMixin {
	@Inject(method = "serverAiStep", at = @At("HEAD"), cancellable = true)
	private void swifttweaks$lazyWhenFar(CallbackInfo ci) {
		Mob mob = (Mob) (Object) this;
		if (Performance.skipThinking(mob)) {
			mob.setNoActionTime(mob.getNoActionTime() + 1); // đồng hồ biến mất của quái vẫn chạy đủ
			ci.cancel();
		}
	}
}
