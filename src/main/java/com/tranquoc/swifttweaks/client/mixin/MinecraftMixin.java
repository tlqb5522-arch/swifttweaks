package com.tranquoc.swifttweaks.client.mixin;

import com.tranquoc.swifttweaks.client.CutThrough;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	@Inject(method = "startAttack", at = @At("HEAD"))
	private void swifttweaks$cutThrough(CallbackInfoReturnable<Boolean> cir) {
		CutThrough.aim((Minecraft) (Object) this);
	}
}
