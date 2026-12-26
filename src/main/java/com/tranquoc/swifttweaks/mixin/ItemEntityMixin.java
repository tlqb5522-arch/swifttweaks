package com.tranquoc.swifttweaks.mixin;

import com.tranquoc.swifttweaks.Feature;
import com.tranquoc.swifttweaks.Saplings;
import com.tranquoc.swifttweaks.TweaksConfig;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
	@Shadow
	private int age;

	@ModifyArg(method = "mergeWithNeighbours", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/AABB;inflate(DDD)Lnet/minecraft/world/phys/AABB;"), index = 0)
	private double swifttweaks$widerX(double reach) {
		return Feature.ITEM_MERGING.on() ? Math.max(reach, TweaksConfig.itemMergeRadius) : reach;
	}

	@ModifyArg(method = "mergeWithNeighbours", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/AABB;inflate(DDD)Lnet/minecraft/world/phys/AABB;"), index = 2)
	private double swifttweaks$widerZ(double reach) {
		return Feature.ITEM_MERGING.on() ? Math.max(reach, TweaksConfig.itemMergeRadius) : reach;
	}

	@Inject(method = "tick", at = @At("TAIL"))
	private void swifttweaks$takeRoot(CallbackInfo ci) {
		if (age > 0 && age % 40 == 0) {
			Saplings.settle((ItemEntity) (Object) this, age);
		}
	}
}
