package com.tranquoc.swifttweaks.mixin;

import com.tranquoc.swifttweaks.Campfires;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Block.class)
public abstract class BlockMixin {
	@Inject(method = "setPlacedBy", at = @At("HEAD"))
	private void swifttweaks$campfirePlaced(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack, CallbackInfo ci) {
		if (level instanceof ServerLevel server && CampfireBlock.isLitCampfire(state)) {
			Campfires.placed(server, pos);
		}
	}
}
