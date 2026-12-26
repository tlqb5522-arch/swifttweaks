package com.tranquoc.swifttweaks;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

// Cổng Nether ở Thế giới chính từ từ biến đất, cát, sỏi quanh nó thành khối của Nether, càng xa càng thưa.
// Chỉ đổi mặt đất tự nhiên; đá, gỗ và Đất ruộng để nguyên để khỏi hỏng nhà cửa, ruộng vườn.
public final class PortalSpread {
	private static final int TRIES = 16;

	private PortalSpread() {}

	public static void tick(ServerLevel level, BlockPos portal, RandomSource random) {
		int radius = TweaksConfig.portalSpreadRadius;
		if (!Feature.PORTAL_SPREAD.on() || radius <= 0 || level.dimension() != Level.OVERWORLD) {
			return;
		}
		for (int i = 0; i < TRIES; i++) {
			double turn = random.nextDouble() * Math.PI * 2.0;
			double out = radius * random.nextDouble();
			BlockPos pos = portal.offset((int) Math.round(Math.cos(turn) * out), random.nextInt(9) - 5, (int) Math.round(Math.sin(turn) * out));
			if (!level.isLoaded(pos)) {
				continue;
			}
			BlockState now = level.getBlockState(pos);
			BlockState next = corrupted(now, level.getBlockState(pos.above()).isAir(), random);
			if (next != null) {
				level.setBlock(pos, next, Block.UPDATE_ALL);
				return; // mỗi lượt một khối
			}
		}
	}

	private static @Nullable BlockState corrupted(BlockState state, boolean open, RandomSource random) {
		if (state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.PODZOL) || state.is(Blocks.MYCELIUM)) {
			return (open && random.nextInt(4) == 0 ? Blocks.CRIMSON_NYLIUM : Blocks.NETHERRACK).defaultBlockState();
		}
		if (state.is(Blocks.DIRT) || state.is(Blocks.COARSE_DIRT) || state.is(Blocks.ROOTED_DIRT)) {
			return Blocks.NETHERRACK.defaultBlockState();
		}
		if (state.is(Blocks.SAND) || state.is(Blocks.RED_SAND)) {
			return Blocks.SOUL_SAND.defaultBlockState();
		}
		return state.is(Blocks.GRAVEL) ? Blocks.SOUL_SOIL.defaultBlockState() : null;
	}
}
