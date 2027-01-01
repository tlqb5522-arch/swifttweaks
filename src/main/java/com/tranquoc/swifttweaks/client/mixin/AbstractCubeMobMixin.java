package com.tranquoc.swifttweaks.client.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.tranquoc.swifttweaks.client.Sparks;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractCubeMob.class)
public abstract class AbstractCubeMobMixin {
	@WrapWithCondition(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"))
	private boolean swifttweaks$blobs(Level level, ParticleOptions particle, double x, double y, double z, double xd, double yd, double zd) {
		AbstractCubeMob self = (AbstractCubeMob) (Object) this;
		return !Sparks.slimeLands(level, self, self.getSize(), x, y, z);
	}
}
