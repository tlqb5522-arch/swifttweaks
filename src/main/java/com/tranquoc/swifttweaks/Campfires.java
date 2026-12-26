package com.tranquoc.swifttweaks;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.phys.AABB;

// Lửa trại đang cháy: hồi máu cho người chơi, thú, bạn đồng hành quanh đó; quái không tự sinh ra gần đó;
// quái đứng gần lúc đặt lửa trại thì bốc cháy.
// Vị trí lửa trại ghi lại theo lúc khối nạp / gỡ, nên không phải dò cả vùng mỗi lần quái sinh ra.
public final class Campfires {
	private static final int HEAL_EVERY = 60;
	private static final int HEAL_TICKS = 120;
	private static final Map<ResourceKey<Level>, Set<BlockPos>> FIRES = new ConcurrentHashMap<>();

	private Campfires() {}

	static void register() {
		ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.register((entity, level) -> {
			if (entity instanceof CampfireBlockEntity) {
				fires(level).add(entity.getBlockPos().immutable());
			}
		});
		ServerBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register((entity, level) -> {
			if (entity instanceof CampfireBlockEntity) {
				fires(level).remove(entity.getBlockPos());
			}
		});
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> FIRES.clear());
		ServerTickEvents.END_LEVEL_TICK.register(level -> {
			if (level.getGameTime() % HEAL_EVERY == 0 && Feature.CAMPFIRE_HEALS.on()) {
				fires(level).forEach(pos -> heal(level, pos));
			}
		});
	}

	private static Set<BlockPos> fires(ServerLevel level) {
		return FIRES.computeIfAbsent(level.dimension(), k -> ConcurrentHashMap.newKeySet());
	}

	private static boolean burning(ServerLevel level, BlockPos pos) {
		return level.isLoaded(pos) && CampfireBlock.isLitCampfire(level.getBlockState(pos));
	}

	public static void heal(ServerLevel level, BlockPos pos) {
		if (!level.hasNearbyAlivePlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 48.0) || !burning(level, pos)) {
			return;
		}
		for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(TweaksConfig.campfireHealRadius),
				e -> e.isAlive() && !(e instanceof Enemy) && !(e instanceof ArmorStand))) {
			entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, HEAL_TICKS, 0, true, false, true));
		}
	}

	// Có lửa trại đang cháy đủ gần để quái không sinh ra ở đây?
	public static boolean repels(ServerLevel level, BlockPos at) {
		if (!Feature.CAMPFIRE_REPELS_MONSTERS.on()) {
			return false;
		}
		int radius = TweaksConfig.campfireRepelRadius;
		for (BlockPos fire : fires(level)) {
			if (Math.abs(fire.getX() - at.getX()) <= radius && Math.abs(fire.getY() - at.getY()) <= radius
					&& Math.abs(fire.getZ() - at.getZ()) <= radius && burning(level, fire)) {
				return true;
			}
		}
		return false;
	}

	public static void placed(ServerLevel level, BlockPos pos) {
		if (Feature.CAMPFIRE_REPELS_MONSTERS.on()) {
			level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(TweaksConfig.campfireHealRadius), e -> e instanceof Enemy)
					.forEach(e -> e.igniteForSeconds(8.0F));
		}
	}
}
