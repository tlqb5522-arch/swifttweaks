package com.tranquoc.swifttweaks;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;

// Bớt việc cho máy ở những chỗ người chơi không để ý.
public final class Performance {
	// Máy chủ có 50 ms cho mỗi nhịp; quá mức này là sắp đuối.
	private static final long STRAINED_NANOS = 42_000_000L;
	private static final int LAZY_INTERVAL = 4;
	private static final float BOSS_HEALTH = 100.0F;

	private Performance() {}

	public static boolean strained(MinecraftServer server) {
		return Feature.LOAD_GUARD.on() && server.getAverageTickTimeNanos() > STRAINED_NANOS;
	}

	// Vào thế giới chỉ chờ 3 × 3 chunk quanh người chơi.
	public static int spawnRadius(int radius) {
		return Feature.FAST_JOIN.on() ? Math.min(radius, 1) : radius;
	}

	// Máy đuối thì ba phần tư số lượt sinh quái tự nhiên được bỏ qua, tới khi hồi lại.
	public static boolean skipSpawning(ServerLevel level) {
		return strained(level.getServer()) && level.getRandom().nextInt(4) != 0;
	}

	// Quái và thú ở xa chỉ "suy nghĩ" và xô đẩy nhau một phần tư số nhịp. Đi, rơi, trôi, lớn lên, biến mất vẫn như thường.
	public static boolean skipThinking(Mob mob) {
		if (!Feature.LAZY_MOBS.on() || (mob.tickCount + mob.getId()) % LAZY_INTERVAL == 0 || !(mob.level() instanceof ServerLevel level)) {
			return false;
		}
		if (mob.getTarget() != null || mob.hurtTime > 0 || mob.isVehicle() || mob.isPassenger() || mob.isLeashed() || mob.hasCustomName()
				|| mob instanceof AbstractVillager || mob instanceof TamableAnimal pet && pet.isTame() || mob.getMaxHealth() >= BOSS_HEALTH
				|| BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getNamespace().equals("soulfellow")) {
			return false;
		}
		double range = strained(level.getServer()) ? TweaksConfig.lazyMobRange / 2.0 : TweaksConfig.lazyMobRange;
		for (Player player : level.players()) {
			if (!player.isSpectator() && player.distanceToSqr(mob) < range * range) {
				return false;
			}
		}
		return true;
	}
}
