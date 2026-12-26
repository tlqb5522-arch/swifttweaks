package com.tranquoc.swifttweaks.mixin;

import com.tranquoc.swifttweaks.Campfires;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.NaturalSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NaturalSpawner.class)
public abstract class NaturalSpawnerMixin {
	@Inject(method = "isValidPositionForMob", at = @At("HEAD"), cancellable = true)
	private static void swifttweaks$nearCampfire(ServerLevel level, Mob mob, double nearestPlayerDistanceSqr, CallbackInfoReturnable<Boolean> cir) {
		if (mob instanceof Enemy && Campfires.repels(level, mob.blockPosition())) {
			cir.setReturnValue(false);
		}
	}
}
