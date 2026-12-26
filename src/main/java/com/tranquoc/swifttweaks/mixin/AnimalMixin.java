package com.tranquoc.swifttweaks.mixin;

import com.tranquoc.swifttweaks.Drops;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.chicken.Chicken;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Animal.class)
public abstract class AnimalMixin {
	@Inject(method = "finalizeSpawnChildFromBreeding", at = @At("TAIL"))
	private void swifttweaks$breedingEggs(ServerLevel level, Animal partner, @Nullable AgeableMob offspring, CallbackInfo ci) {
		if ((Object) this instanceof Chicken chicken) {
			Drops.breedingEggs(level, chicken);
		}
	}
}
