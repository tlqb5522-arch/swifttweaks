package com.tranquoc.swifttweaks.client.mixin;

import com.tranquoc.swifttweaks.Feature;
import com.tranquoc.swifttweaks.client.CutThrough;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	@Inject(method = "startAttack", at = @At("HEAD"))
	private void swifttweaks$cutThrough(CallbackInfoReturnable<Boolean> cir) {
		CutThrough.aim((Minecraft) (Object) this);
	}

	// Thế giới mới: game giữ màn hình chờ thêm nửa giây dù đã nạp xong.
	@ModifyArg(method = "doWorldLoad", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/LevelLoadTracker;<init>(J)V"))
	private long swifttweaks$noExtraWait(long millis) {
		return Feature.FAST_JOIN.on() ? 0L : millis;
	}
}
