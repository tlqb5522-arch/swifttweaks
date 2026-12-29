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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// Lửa trại đang cháy: hồi máu cho người chơi, thú, bạn đồng hành quanh đó; quái không tự sinh ra gần đó;
// vùng an toàn sát lửa (campfireGuardRadius): quái bước vào thì cháy tới khi ra khỏi và bỏ chạy, quái ở ngoài không nhắm vào
// ai ở trong, trừ khi chính người đó vừa đánh nó.
// Vị trí lửa trại ghi lại theo lúc khối nạp / gỡ, nên không phải dò cả vùng mỗi lần quái sinh ra.
public final class Campfires {
	private static final int HEAL_EVERY = 60;
	private static final int HEAL_TICKS = 120;
	private static final int GUARD_EVERY = 10;
	private static final int GRUDGE_TICKS = 100;
	private static final float BOSS_HEALTH = 100.0F;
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
			if (level.getGameTime() % GUARD_EVERY == 0 && guards()) {
				fires(level).forEach(pos -> driveOut(level, pos));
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

	private static boolean guards() {
		return Feature.CAMPFIRE_REPELS_MONSTERS.on() && TweaksConfig.campfireGuardRadius > 0;
	}

	// Vùng an toàn hình trụ: tròn theo mặt đất, cao thấp một nửa bán kính (ít nhất 4 khối).
	private static boolean inside(BlockPos fire, Entity entity) {
		double dx = entity.getX() - fire.getX() - 0.5;
		double dz = entity.getZ() - fire.getZ() - 0.5;
		int radius = TweaksConfig.campfireGuardRadius;
		return dx * dx + dz * dz <= (double) radius * radius && Math.abs(entity.getY() - fire.getY()) <= Math.max(4, radius / 2);
	}

	// Trùm, quái đang trong cuộc đột kích, và quái người chơi giữ lại (đặt tên, buộc dây, nhốt trong thuyền hay xe mỏ, đang chữa) thì để yên.
	private static boolean bound(Mob mob) {
		return mob instanceof Enemy && mob.getMaxHealth() < BOSS_HEALTH && !mob.hasCustomName() && !mob.isLeashed()
				&& (mob.getVehicle() == null || mob.getVehicle() instanceof LivingEntity)
				&& !(mob instanceof Raider raider && raider.hasActiveRaid())
				&& !(mob instanceof ZombieVillager villager && villager.isConverting());
	}

	// Piglin, Người Ender, Piglin thây ma: không tự gây sự thì không đốt, không đuổi.
	private static boolean peaceable(Mob mob) {
		return mob instanceof NeutralMob || mob instanceof Piglin;
	}

	// Quái này không được nhắm vào mục tiêu vì mục tiêu đang ở cạnh lửa trại?
	public static boolean shelters(Mob mob, LivingEntity target) {
		if (!(mob.level() instanceof ServerLevel level) || !guards() || !bound(mob)) {
			return false;
		}
		if (mob.getLastHurtByMob() == target && mob.tickCount - mob.getLastHurtByMobTimestamp() < GRUDGE_TICKS) {
			return false;
		}
		for (BlockPos fire : fires(level)) {
			if (inside(fire, target) && burning(level, fire)) {
				return true;
			}
		}
		return false;
	}

	public static void driveOut(ServerLevel level, BlockPos fire) {
		if (!level.hasNearbyAlivePlayer(fire.getX() + 0.5, fire.getY() + 0.5, fire.getZ() + 0.5, 64.0) || !burning(level, fire)) {
			return;
		}
		Vec3 heart = Vec3.atBottomCenterOf(fire);
		for (Mob mob : level.getEntitiesOfClass(Mob.class, new AABB(fire).inflate(TweaksConfig.campfireGuardRadius),
				m -> m.isAlive() && bound(m) && !peaceable(m) && inside(fire, m))) {
			if (!mob.isInWaterOrRain()) {
				mob.igniteForSeconds(3.0F);
			}
			if (mob instanceof PathfinderMob walker) {
				if (walker.getNavigation().isDone() || walker.tickCount % 40 < GUARD_EVERY) {
					Vec3 away = DefaultRandomPos.getPosAway(walker, TweaksConfig.campfireGuardRadius + 4, 5, heart);
					if (away != null) {
						walker.getNavigation().moveTo(away.x, away.y, away.z, 1.3);
					}
				}
			} else { // Slime, Phantom, Hồn ma bay... không biết tìm đường: hất ra
				Vec3 push = mob.position().subtract(heart).multiply(1.0, 0.0, 1.0).normalize().scale(0.4);
				mob.push(push.x, 0.1, push.z);
			}
		}
	}

	public static void placed(ServerLevel level, BlockPos pos) {
		if (guards()) {
			driveOut(level, pos);
		}
	}
}
