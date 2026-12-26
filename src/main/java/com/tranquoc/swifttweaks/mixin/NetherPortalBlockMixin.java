package com.tranquoc.swifttweaks.mixin;

import com.tranquoc.swifttweaks.PortalSpread;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetherPortalBlock.class)
public abstract class NetherPortalBlockMixin {
	@Inject(method = "randomTick", at = @At("HEAD"))
	private void swifttweaks$spread(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
		PortalSpread.tick(level, pos, random);
	}
}
