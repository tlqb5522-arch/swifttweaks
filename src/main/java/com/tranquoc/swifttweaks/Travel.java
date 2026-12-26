package com.tranquoc.swifttweaks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

// Đi đường mòn nhanh hơn, Vật tổ cứu khi rơi xuống hư không, ngủ đủ giấc thì hồi sức.
public final class Travel {
	private static final Identifier PATH_SPEED = Identifier.fromNamespaceAndPath(SwiftTweaks.MOD_ID, "path_speed");
	private static final Map<UUID, GlobalPos> SAFE_GROUND = new HashMap<>();
	private static final int ASLEEP_LONG_ENOUGH = 100;

	private Travel() {}

	static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 5 == 0) {
				server.getPlayerList().getPlayers().forEach(Travel::tick);
			}
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> SAFE_GROUND.remove(handler.player.getUUID()));
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> SAFE_GROUND.clear());
		EntitySleepEvents.STOP_SLEEPING.register((entity, bed) -> {
			if (Feature.SLEEP_HEALS.on() && entity instanceof ServerPlayer player && player.getSleepTimer() >= ASLEEP_LONG_ENOUGH) {
				rest(player);
			}
		});
	}

	public static void tick(ServerPlayer player) {
		if (!player.onGround()) {
			return; // đang nhảy thì giữ nguyên tốc độ
		}
		BlockPos feet = player.blockPosition();
		var level = player.level();
		// Đường mòn thấp hơn một khối một chút nên chân nằm ngay trong ô của nó.
		boolean onPath = Feature.PATH_SPEED.on() && (level.getBlockState(feet).is(Blocks.DIRT_PATH) || level.getBlockState(feet.below()).is(Blocks.DIRT_PATH));
		var speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
		if (speed != null && speed.hasModifier(PATH_SPEED) != onPath) {
			if (onPath) {
				speed.addTransientModifier(new AttributeModifier(PATH_SPEED, TweaksConfig.pathSpeedPercent / 100.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
			} else {
				speed.removeModifier(PATH_SPEED);
			}
		}
		if (level.getBlockState(feet.below()).isCollisionShapeFullBlock(level, feet.below()) && level.getFluidState(feet).isEmpty()) {
			SAFE_GROUND.put(player.getUUID(), GlobalPos.of(level.dimension(), feet));
		}
	}

	// Gọi khi người chơi bắt đầu bị hư không gây sát thương. Trả về true nếu đã cứu.
	public static boolean rescue(ServerPlayer player) {
		GlobalPos ground = SAFE_GROUND.get(player.getUUID());
		if (!Feature.VOID_TOTEM.on() || ground == null || ground.dimension() != player.level().dimension()) {
			return false;
		}
		for (InteractionHand hand : InteractionHand.values()) {
			ItemStack stack = player.getItemInHand(hand);
			if (!stack.has(DataComponents.DEATH_PROTECTION)) {
				continue;
			}
			player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
			stack.consume(1, player);
			player.stopRiding();
			player.resetFallDistance();
			player.setDeltaMovement(0.0, 0.0, 0.0);
			player.teleportTo(ground.pos().getX() + 0.5, ground.pos().getY(), ground.pos().getZ() + 0.5);
			player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200));
			player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
			player.level().broadcastEntityEvent(player, EntityEvent.PROTECTED_FROM_DEATH);
			return true;
		}
		return false;
	}

	public static void rest(ServerPlayer player) {
		player.setHealth(player.getMaxHealth());
		List<Holder<MobEffect>> bad = new ArrayList<>();
		for (MobEffectInstance effect : player.getActiveEffects()) {
			if (effect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
				bad.add(effect.getEffect());
			}
		}
		bad.forEach(player::removeEffect);
	}
}
