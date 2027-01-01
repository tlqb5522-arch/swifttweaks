package com.tranquoc.swifttweaks.client;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

final class SparkParticles {
	private static final Quaternionf FLAT = new Quaternionf().rotateX(-Mth.HALF_PI);

	private SparkParticles() {}

	// size chỉ dùng cho giọt nhớt.
	record Spot(ClientLevel level, double x, double y, double z, double size, RandomSource random) {}

	// Hạt đứng yên (hoặc bay lên), chạy hết bộ hình rồi tắt.
	static final class Still extends SingleQuadParticle {
		private final SpriteSet sprites;
		private final boolean flat;
		private final boolean bright;

		private Still(Spot at, SpriteSet sprites, float size, int lifetime, boolean flat, boolean bright) {
			super(at.level, at.x, at.y, at.z, sprites.first());
			this.sprites = sprites;
			this.flat = flat;
			this.bright = bright;
			this.lifetime = lifetime;
			scale(size);
			setSpriteFromAge(sprites);
		}

		static Particle sparkle(SpriteSet sprites, Spot at) {
			return new Still(at, sprites, 1.1F, 5 + at.random.nextInt(4), false, true);
		}

		static Particle charge(SpriteSet sprites, Spot at) {
			return new Still(at, sprites, 1.25F, 8 + at.random.nextInt(4), false, true);
		}

		static Particle soul(SpriteSet sprites, Spot at) {
			Still soul = new Still(at, sprites, 3.0F + at.random.nextFloat(), 16 + at.random.nextInt(5), false, false);
			soul.setParticleSpeed((at.random.nextDouble() * 2 - 1) / 10, 0.1 + at.random.nextDouble() / 10, (at.random.nextDouble() * 2 - 1) / 10);
			return soul;
		}

		static Particle ripple(SpriteSet sprites, Spot at) {
			Still ripple = new Still(at, sprites, 2.0F + at.random.nextInt(11) / 10.0F, 5 + at.random.nextInt(3), true, false);
			int water = BiomeColors.getAverageWaterColor(at.level, BlockPos.containing(at.x, at.y, at.z));
			ripple.setColor(pale(water >> 16), pale(water >> 8), pale(water));
			return ripple;
		}

		// Pha nửa trắng, không thì gợn chìm hẳn vào màu nước.
		private static float pale(int channel) {
			return ((channel & 255) / 255.0F + 1.0F) / 2.0F;
		}

		@Override
		public void tick() {
			super.tick();
			if (age > lifetime / 2) {
				setAlpha(Math.clamp(1.0F - (age - lifetime / 2.0F) / lifetime, 0.0F, 1.0F));
			}
			if (!removed) {
				setSpriteFromAge(sprites);
			}
		}

		@Override
		protected int getLightCoords(float partialTicks) {
			return bright ? 15728880 : super.getLightCoords(partialTicks);
		}

		@Override
		protected void extractRotatedQuad(QuadParticleRenderState state, Camera camera, Quaternionf rotation, float partialTicks) {
			super.extractRotatedQuad(state, camera, flat ? FLAT : rotation, partialTicks);
		}

		@Override
		protected Layer getLayer() {
			return Layer.TRANSLUCENT;
		}
	}

	// Mảnh văng ra rồi rơi xuống nằm trên đất.
	static final class Chip extends SingleQuadParticle {
		private final float spin;

		private Chip(Spot at, SpriteSet sprites, float size, int lifetime, float gravity, float spin) {
			super(at.level, at.x, at.y, at.z, sprites.get(at.random));
			this.lifetime = lifetime;
			this.gravity = gravity;
			this.spin = at.random.nextBoolean() ? spin : -spin;
			scale(size + at.random.nextInt(6) / 10.0F);
		}

		private Chip thrown(RandomSource random, double up) {
			setParticleSpeed((random.nextDouble() * 2 - 1) * 0.12, up + random.nextDouble() * 0.1, (random.nextDouble() * 2 - 1) * 0.12);
			roll = oRoll = random.nextFloat() * Mth.TWO_PI;
			return this;
		}

		static Particle solid(SpriteSet sprites, Spot at) {
			return new Chip(at, sprites, 1.1F, 22 + at.random.nextInt(20), 0.9F, 0.0F).thrown(at.random, 0.18);
		}

		static Particle feather(SpriteSet sprites, Spot at) {
			return new Chip(at, sprites, 0.85F, 34 + at.random.nextInt(24), 0.28F, 0.05F).thrown(at.random, 0.12);
		}

		static Particle slime(SpriteSet sprites, Spot at) {
			Chip blob = new Chip(at, sprites, (float) at.size, 10 + at.random.nextInt(7), 1.0F, 0.0F);
			blob.setAlpha(0.8F);
			return blob;
		}

		@Override
		public void tick() {
			super.tick();
			oRoll = roll;
			if (onGround) {
				setParticleSpeed(0.0, 0.0, 0.0);
			} else {
				roll += spin;
			}
			if (age > lifetime / 2) {
				setAlpha(Math.clamp(1.0F - (age - lifetime / 2.0F) / lifetime, 0.0F, 1.0F));
			}
		}

		@Override
		protected Layer getLayer() {
			return Layer.TRANSLUCENT;
		}
	}
}
