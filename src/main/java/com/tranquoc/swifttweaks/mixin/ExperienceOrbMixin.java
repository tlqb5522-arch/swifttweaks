package com.tranquoc.swifttweaks.mixin;

import com.tranquoc.swifttweaks.Feature;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Game chỉ gộp các quả cầu kinh nghiệm cùng giá trị, mà nhặt thì vẫn từng quả một. Ở đây cộng thẳng giá trị vào một quả,
// nên cả đống thành một, chạm vào là nhận hết trong một lần.
@Mixin(ExperienceOrb.class)
public abstract class ExperienceOrbMixin {
	@Unique
	private static final double REACH = 1.0;
	// Game lưu giá trị bằng số 16 bit.
	@Unique
	private static final int MAX_VALUE = Short.MAX_VALUE;

	@Shadow
	private int age;
	@Shadow
	private int count;

	@Shadow
	private void setValue(int value) {}

	@Unique
	private long swifttweaks$total() {
		return (long) ((ExperienceOrb) (Object) this).getValue() * count;
	}

	@Inject(method = "scanForMerges", at = @At("HEAD"), cancellable = true)
	private void swifttweaks$mergeAll(CallbackInfo ci) {
		ExperienceOrb self = (ExperienceOrb) (Object) this;
		if (!Feature.ORB_MERGING.on() || !(self.level() instanceof ServerLevel level)) {
			return;
		}
		ci.cancel();
		for (ExperienceOrb orb : level.getEntities(EntityTypeTest.forClass(ExperienceOrb.class), self.getBoundingBox().inflate(REACH), orb -> orb != self && !orb.isRemoved())) {
			ExperienceOrbMixin other = (ExperienceOrbMixin) (Object) orb;
			long sum = swifttweaks$total() + other.swifttweaks$total();
			if (sum > MAX_VALUE) {
				continue;
			}
			setValue((int) sum);
			count = 1;
			age = Math.min(age, other.age);
			orb.discard();
		}
	}

	@Inject(method = "tryMergeToExisting", at = @At("HEAD"), cancellable = true)
	private static void swifttweaks$addToNearby(ServerLevel level, Vec3 pos, int value, CallbackInfoReturnable<Boolean> cir) {
		if (!Feature.ORB_MERGING.on()) {
			return;
		}
		for (ExperienceOrb orb : level.getEntities(EntityTypeTest.forClass(ExperienceOrb.class), AABB.ofSize(pos, 1.0, 1.0, 1.0), orb -> !orb.isRemoved())) {
			ExperienceOrbMixin other = (ExperienceOrbMixin) (Object) orb;
			long sum = other.swifttweaks$total() + value;
			if (sum <= MAX_VALUE) {
				other.setValue((int) sum);
				other.count = 1;
				other.age = 0;
				cir.setReturnValue(true);
				return;
			}
		}
		cir.setReturnValue(false);
	}
}
