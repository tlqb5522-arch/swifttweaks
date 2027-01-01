package com.tranquoc.swifttweaks;

import com.tranquoc.swifttweaks.mixin.BlockStateBaseAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TorchflowerCropBlock;
import net.minecraft.world.level.block.state.BlockState;

// Hoa đuốc tỏa sáng, cây non sáng dần theo tuổi. Độ sáng của khối đặt một lần lúc mở game, nên bật tắt thì phải mở lại game.
final class Torchflower {
	private Torchflower() {}

	static void light() {
		if (!Feature.GLOWING_TORCHFLOWER.on()) {
			return;
		}
		set(Blocks.TORCHFLOWER, 12);
		set(Blocks.POTTED_TORCHFLOWER, 14);
		for (BlockState state : Blocks.TORCHFLOWER_CROP.getStateDefinition().getPossibleStates()) {
			((BlockStateBaseAccessor) state).swifttweaks$setLightEmission(state.getValue(TorchflowerCropBlock.AGE) == 0 ? 3 : 7);
		}
	}

	private static void set(Block block, int light) {
		for (BlockState state : block.getStateDefinition().getPossibleStates()) {
			((BlockStateBaseAccessor) state).swifttweaks$setLightEmission(light);
		}
	}
}
