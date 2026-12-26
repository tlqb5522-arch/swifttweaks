package com.tranquoc.swifttweaks;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

// Cây non rơi trên đất mà không ai nhặt thì tự bén rễ. Cách cây khác ít nhất hai khối để rừng không mọc đặc.
public final class Saplings {
	private static final int GAP = 2;

	private Saplings() {}

	public static void settle(ItemEntity entity, int age) {
		Level level = entity.level();
		if (!Feature.SELF_PLANTING.on() || level.isClientSide() || age < TweaksConfig.selfPlantingSeconds * 20 || !entity.onGround()) {
			return;
		}
		ItemStack stack = entity.getItem();
		if (!(stack.getItem() instanceof BlockItem item) || !item.getBlock().defaultBlockState().is(BlockTags.SAPLINGS)) {
			return;
		}
		BlockPos pos = entity.blockPosition();
		BlockState sapling = item.getBlock().defaultBlockState();
		if (!level.getBlockState(pos).canBeReplaced() || !level.getFluidState(pos).isEmpty() || !sapling.canSurvive(level, pos)) {
			return;
		}
		for (BlockPos near : BlockPos.betweenClosed(pos.offset(-GAP, 0, -GAP), pos.offset(GAP, 1, GAP))) {
			BlockState state = level.getBlockState(near);
			if (state.is(BlockTags.SAPLINGS) || state.is(BlockTags.LOGS)) {
				return;
			}
		}
		level.setBlock(pos, sapling, Block.UPDATE_ALL);
		SwiftTweaks.playPlaceSound(level, pos, "grass");
		ItemStack rest = stack.copy();
		rest.shrink(1);
		if (rest.isEmpty()) {
			entity.discard();
		} else {
			entity.setItem(rest);
		}
	}
}
