package com.tranquoc.swifttweaks.mixin;

import com.tranquoc.swifttweaks.Campfires;
import com.tranquoc.swifttweaks.Performance;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NaturalSpawner.class)
public abstract class NaturalSpawnerMixin {
	@Inject(method = "spawnForChunk", at = @At("HEAD"), cancellable = true)
	private static void swifttweaks$easeOff(ServerLevel level, LevelChunk chunk, NaturalSpawner.SpawnState state, List<MobCategory> categories, CallbackInfo ci) {
		if (Performance.skipSpawning(level)) {
			ci.cancel();
		}
	}

	@Inject(method = "isValidPositionForMob", at = @At("HEAD"), cancellable = true)
	private static void swifttweaks$nearCampfire(ServerLevel level, Mob mob, double nearestPlayerDistanceSqr, CallbackInfoReturnable<Boolean> cir) {
		if (mob instanceof Enemy && Campfires.repels(level, mob.blockPosition())) {
			cir.setReturnValue(false);
		}
	}
}
