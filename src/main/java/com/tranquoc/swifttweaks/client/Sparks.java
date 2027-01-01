package com.tranquoc.swifttweaks.client;

import com.tranquoc.swifttweaks.Feature;
import com.tranquoc.swifttweaks.SwiftTweaks;
import java.util.function.BiFunction;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.chicken.ChickenVariants;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jspecify.annotations.Nullable;

// Các hạt nhỏ cho cảnh vật, ý tưởng và hình của mod Visuality (PinkGoosik, giấy phép MIT, xem THIRD-PARTY.md); mã viết lại.
public final class Sparks {
	private static final double SEEN = 32.0;
	private static final int RAIN_RADIUS = 16;
	private static final int RAIN_DROPS = 10;
	// Thẻ chung, gồm cả quặng của mod khác.
	private static final TagKey<Block> GOLD_ORES = ores("gold");
	private static final TagKey<Block> DIAMOND_ORES = ores("diamond");
	private static final TagKey<Block> EMERALD_ORES = ores("emerald");

	private static final SimpleParticleType SPARKLE = add("sparkle", SparkParticles.Still::sparkle);
	private static final SimpleParticleType CHARGE = add("charge", SparkParticles.Still::charge);
	private static final SimpleParticleType SOUL = add("soul", SparkParticles.Still::soul);
	private static final SimpleParticleType WATER_CIRCLE = add("water_circle", SparkParticles.Still::ripple);
	private static final SimpleParticleType BONE = add("bone", SparkParticles.Chip::solid);
	private static final SimpleParticleType WITHER_BONE = add("wither_bone", SparkParticles.Chip::solid);
	private static final SimpleParticleType EMERALD = add("emerald", SparkParticles.Chip::solid);
	private static final SimpleParticleType FEATHER = add("feather", SparkParticles.Chip::feather);
	private static final SimpleParticleType COLD_FEATHER = add("cold_feather", SparkParticles.Chip::feather);
	private static final SimpleParticleType WARM_FEATHER = add("warm_feather", SparkParticles.Chip::feather);
	private static final SimpleParticleType SMALL_SLIME = add("small_slime_blob", SparkParticles.Chip::slime);
	private static final SimpleParticleType MEDIUM_SLIME = add("medium_slime_blob", SparkParticles.Chip::slime);
	private static final SimpleParticleType BIG_SLIME = add("big_slime_blob", SparkParticles.Chip::slime);

	private Sparks() {}

	private static TagKey<Block> ores(String metal) {
		return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("c", "ores/" + metal));
	}

	private static SimpleParticleType add(String name, BiFunction<SpriteSet, SparkParticles.Spot, net.minecraft.client.particle.Particle> make) {
		SimpleParticleType type = Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(SwiftTweaks.MOD_ID, name), FabricParticleTypes.simple());
		ParticleProviderRegistry.getInstance().register(type, sprites -> (ParticleProvider<SimpleParticleType>) (options, level, x, y, z, xd, yd, zd, random) ->
				make.apply(sprites, new SparkParticles.Spot(level, x, y, z, yd, random)));
		return type;
	}

	static void register() {
		ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
			if (Feature.MORE_PARTICLES.on() && minecraft.level != null && minecraft.player != null && !minecraft.isPaused()
					&& minecraft.options.particles().get() != ParticleStatus.MINIMAL) {
				aroundCreatures(minecraft, minecraft.level, minecraft.player);
				rainOnWater(minecraft.level, minecraft.player);
			}
		});
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
			if (level.isClientSide() && Feature.MORE_PARTICLES.on() && entity instanceof LivingEntity living && living.isAlive() && living.hurtTime == 0) {
				chips(level, living, player.getAttributeValue(Attributes.ATTACK_DAMAGE));
			}
			return InteractionResult.PASS;
		});
	}

	// ---- sinh vật

	private static void aroundCreatures(Minecraft minecraft, ClientLevel level, LocalPlayer player) {
		RandomSource random = level.getRandom();
		for (Entity entity : level.entitiesForRendering()) {
			if (!(entity instanceof LivingEntity living) || !living.isAlive() || living.distanceToSqr(player) > SEEN * SEEN) {
				continue;
			}
			if (living instanceof Creeper creeper && creeper.isPowered() && random.nextInt(20) == 0) {
				put(level, CHARGE, living.getX() + random.nextFloat() * 2 - 1, living.getY() + 1 + random.nextFloat(), living.getZ() + random.nextFloat() * 2 - 1);
			}
			if (living.isSprinting() && living.onGround() && random.nextInt(5) == 0 && level.getBlockState(living.getOnPos()).is(BlockTags.WITHER_SUMMON_BASE_BLOCKS)) {
				put(level, SOUL, living.getX(), living.getY() + 0.1, living.getZ());
			}
			if (living != player || !minecraft.options.getCameraType().isFirstPerson()) {
				shinyArmor(level, living, random);
			}
		}
	}

	private static void shinyArmor(ClientLevel level, LivingEntity living, RandomSource random) {
		if (living.isBaby() || living.isInvisible() || random.nextInt(14) != 0) {
			return;
		}
		EquipmentSlot slot = switch (random.nextInt(4)) {
			case 0 -> EquipmentSlot.FEET;
			case 1 -> EquipmentSlot.LEGS;
			case 2 -> EquipmentSlot.CHEST;
			default -> EquipmentSlot.HEAD;
		};
		if (shiny(living.getItemBySlot(slot))) {
			double share = switch (slot) {
				case FEET -> 0.13;
				case LEGS -> 0.34;
				case CHEST -> 0.6;
				default -> 0.95;
			};
			put(level, SPARKLE, living.getX() + random.nextFloat() - 0.5, living.getY() + living.getBbHeight() * share + (random.nextFloat() - 0.5) * 0.4, living.getZ() + random.nextFloat() - 0.5);
		}
	}

	private static boolean shiny(ItemStack stack) {
		Item item = stack.getItem();
		return item == Items.DIAMOND_HELMET || item == Items.DIAMOND_CHESTPLATE || item == Items.DIAMOND_LEGGINGS || item == Items.DIAMOND_BOOTS
				|| item == Items.GOLDEN_HELMET || item == Items.GOLDEN_CHESTPLATE || item == Items.GOLDEN_LEGGINGS || item == Items.GOLDEN_BOOTS;
	}

	// Đánh trúng thì văng xương, lông, ngọc; đánh càng mạnh càng nhiều.
	private static void chips(Level level, LivingEntity living, double damage) {
		SimpleParticleType chip = chip(living);
		if (chip != null) {
			RandomSource random = level.getRandom();
			for (int i = Math.clamp((long) (damage / 2), 1, 10); i > 0; i--) {
				put(level, chip, living.getX(), living.getY() + 0.2 + random.nextDouble() * living.getBbHeight() * 0.8, living.getZ());
			}
		}
	}

	private static @Nullable SimpleParticleType chip(LivingEntity living) {
		EntityType<?> type = living.getType();
		if (living instanceof Chicken chicken) {
			return chicken.getVariant().is(ChickenVariants.COLD) ? COLD_FEATHER : chicken.getVariant().is(ChickenVariants.WARM) ? WARM_FEATHER : FEATHER;
		}
		return type == EntityTypes.SKELETON || type == EntityTypes.STRAY || type == EntityTypes.SKELETON_HORSE || type == EntityTypes.BOGGED || type == EntityTypes.PARCHED ? BONE
				: type == EntityTypes.WITHER_SKELETON ? WITHER_BONE
				: type == EntityTypes.VILLAGER ? EMERALD : null;
	}

	// Slime chạm đất: giọt nhớt thay cho mảnh vật phẩm của game.
	public static boolean slimeLands(Level level, Entity slime, int size, double x, double y, double z) {
		if (!Feature.MORE_PARTICLES.on() || slime.getType() != EntityTypes.SLIME || !level.isClientSide()) {
			return false;
		}
		level.addParticle(size == 1 ? SMALL_SLIME : size == 2 ? MEDIUM_SLIME : BIG_SLIME, x, y, z, 0.0, size > 2 ? 2.0 : 1.0, 0.0);
		return true;
	}

	// ---- cảnh vật

	public static void besideBlock(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (!Feature.MORE_PARTICLES.on()) {
			return;
		}
		if (random.nextInt(200) == 0 && state.is(BlockTags.WITHER_SUMMON_BASE_BLOCKS) && level.getBlockState(pos.above()).isAir()) {
			put(level, SOUL, pos.getX() + random.nextDouble(), pos.getY() + 1.1, pos.getZ() + random.nextDouble());
		}
		if (state.is(GOLD_ORES) || state.is(DIAMOND_ORES) || state.is(EMERALD_ORES)) {
			for (Direction side : Direction.values()) {
				if (random.nextInt(5) == 0 && !level.getBlockState(pos.relative(side)).isSolidRender()) {
					double x = side.getAxis() == Direction.Axis.X ? 0.5 + 0.5625 * side.getStepX() : random.nextFloat();
					double y = side.getAxis() == Direction.Axis.Y ? 0.5 + 0.5625 * side.getStepY() : random.nextFloat();
					double z = side.getAxis() == Direction.Axis.Z ? 0.5 + 0.5625 * side.getStepZ() : random.nextFloat();
					put(level, SPARKLE, pos.getX() + x, pos.getY() + y, pos.getZ() + z);
				}
			}
		}
	}

	private static void rainOnWater(ClientLevel level, LocalPlayer player) {
		if (!level.isRaining() || player.isUnderWater()) {
			return;
		}
		RandomSource random = level.getRandom();
		for (int i = RAIN_DROPS / 2 + random.nextInt(RAIN_DROPS); i > 0; i--) {
			BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, player.blockPosition().offset(random.nextInt(RAIN_RADIUS) - RAIN_RADIUS / 2, 0, random.nextInt(RAIN_RADIUS) - RAIN_RADIUS / 2));
			BlockPos water = top.below();
			if (level.getBlockState(water).is(Blocks.WATER) && level.getFluidState(water).isSource() && level.getBlockState(top).isAir()
					&& level.getBiome(top).value().getPrecipitationAt(top, level.getSeaLevel()) == Biome.Precipitation.RAIN) {
				put(level, WATER_CIRCLE, top.getX() + random.nextDouble(), top.getY() - 0.06, top.getZ() + random.nextDouble());
			}
		}
	}

	private static void put(Level level, SimpleParticleType type, double x, double y, double z) {
		level.addParticle(type, x, y, z, 0.0, 0.0, 0.0);
	}
}
