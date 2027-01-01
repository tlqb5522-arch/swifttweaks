package com.tranquoc.swifttweaks.mixin;

import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(FoodData.class)
public interface FoodDataAccessor {
	@Accessor("exhaustionLevel")
	float swifttweaks$getExhaustion();

	@Accessor("exhaustionLevel")
	void swifttweaks$setExhaustion(float exhaustion);
}
