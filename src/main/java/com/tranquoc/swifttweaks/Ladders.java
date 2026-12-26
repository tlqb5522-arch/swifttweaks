package com.tranquoc.swifttweaks;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;

// Cầm Thang bấm vào Thang: nối thêm một bậc xuống dưới; dưới hết chỗ thì nối lên trên. Khỏi phải với tay hay bắc giàn.
public final class Ladders {
	private static final int REACH = 128;

	private Ladders() {}

	static void register() {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			ItemStack stack = player.getItemInHand(hand);
			BlockState state = level.getBlockState(hit.getBlockPos());
			if (!Feature.DROP_LADDER.on() || !stack.is(Items.LADDER) || !state.is(Blocks.LADDER) || player.isSpectator() || player.isShiftKeyDown()) {
				return InteractionResult.PASS;
			}
			BlockPos next = extend(level, player, hit.getBlockPos(), state, stack);
			if (next == null) {
				return InteractionResult.PASS;
			}
			if (!level.isClientSide()) {
				level.setBlock(next, placedAt(level, next, state), Block.UPDATE_ALL);
				SwiftTweaks.playPlaceSound(level, next, "ladder");
				stack.consume(1, player);
			}
			return InteractionResult.SUCCESS;
		});
	}

	private static @Nullable BlockPos extend(Level level, Player player, BlockPos from, BlockState ladder, ItemStack stack) {
		for (Direction direction : new Direction[] {Direction.DOWN, Direction.UP}) {
			BlockPos.MutableBlockPos pos = from.mutable();
			for (int i = 0; i < REACH; i++) {
				pos.move(direction);
				BlockState there = level.getBlockState(pos);
				if (there.is(Blocks.LADDER) && there.getValue(LadderBlock.FACING) == ladder.getValue(LadderBlock.FACING)) {
					continue;
				}
				if (!level.isOutsideBuildHeight(pos) && there.canBeReplaced() && placedAt(level, pos, ladder).canSurvive(level, pos)
						&& player.mayUseItemAt(pos, ladder.getValue(LadderBlock.FACING), stack)) {
					return pos.immutable();
				}
				break;
			}
		}
		return null;
	}

	private static BlockState placedAt(Level level, BlockPos pos, BlockState ladder) {
		return Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, ladder.getValue(LadderBlock.FACING))
				.setValue(LadderBlock.WATERLOGGED, level.getFluidState(pos).is(Fluids.WATER));
	}
}
