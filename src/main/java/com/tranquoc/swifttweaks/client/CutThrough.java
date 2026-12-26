package com.tranquoc.swifttweaks.client;

import com.tranquoc.swifttweaks.Feature;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

// Vung kiếm xuyên qua cỏ, hoa, cây trồng để trúng con vật đứng sau, thay vì chém cỏ.
public final class CutThrough {
	private CutThrough() {}

	public static void aim(Minecraft minecraft) {
		Player player = minecraft.player;
		if (!Feature.CUT_THROUGH.on() || player == null || minecraft.level == null || !(minecraft.hitResult instanceof BlockHitResult block)
				|| block.getType() != HitResult.Type.BLOCK || !minecraft.level.getBlockState(block.getBlockPos()).getCollisionShape(minecraft.level, block.getBlockPos()).isEmpty()) {
			return;
		}
		double reach = player.entityInteractionRange();
		Vec3 eye = player.getEyePosition(1.0F);
		Vec3 end = eye.add(player.getViewVector(1.0F).scale(reach));
		HitResult wall = minecraft.level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
		if (wall.getType() != HitResult.Type.MISS) {
			end = wall.getLocation();
		}
		EntityHitResult target = ProjectileUtil.getEntityHitResult(player, eye, end, player.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1.0),
				EntitySelector.CAN_BE_PICKED.and(e -> e instanceof LivingEntity && !e.isPassengerOfSameVehicle(player)), eye.distanceToSqr(end));
		if (target != null) {
			minecraft.hitResult = target;
		}
	}
}
