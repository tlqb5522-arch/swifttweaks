package com.tranquoc.swifttweaks.mixin;

import com.tranquoc.swifttweaks.Feature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Mở một cánh thì cánh đối diện mở theo; khom người thì chỉ mở một cánh.
@Mixin(DoorBlock.class)
public abstract class DoorBlockMixin {
	@Inject(method = "useWithoutItem", at = @At("RETURN"))
	private void swifttweaks$otherLeaf(BlockState before, Level level, BlockPos pos, Player player, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
		BlockState now = level.getBlockState(pos);
		if (!Feature.DOUBLE_DOORS.on() || !cir.getReturnValue().consumesAction() || player.isShiftKeyDown() || !(now.getBlock() instanceof DoorBlock)) {
			return;
		}
		Direction facing = now.getValue(DoorBlock.FACING);
		boolean left = now.getValue(DoorBlock.HINGE) == DoorHingeSide.LEFT;
		BlockPos other = pos.relative(left ? facing.getClockWise() : facing.getCounterClockWise());
		BlockState pair = level.getBlockState(other);
		if (pair.getBlock() instanceof DoorBlock door && door.type().canOpenByHand() && pair.getValue(DoorBlock.FACING) == facing
				&& pair.getValue(DoorBlock.HINGE) != now.getValue(DoorBlock.HINGE) && pair.getValue(DoorBlock.HALF) == now.getValue(DoorBlock.HALF)) {
			door.setOpen(player, level, pair, other, now.getValue(DoorBlock.OPEN));
		}
	}
}
