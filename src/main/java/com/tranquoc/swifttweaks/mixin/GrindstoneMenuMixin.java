package com.tranquoc.swifttweaks.mixin;

import com.tranquoc.swifttweaks.GrindHolder;
import com.tranquoc.swifttweaks.Grinding;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GrindstoneMenu.class)
public abstract class GrindstoneMenuMixin implements GrindHolder {
	@Shadow
	@Final
	private Container repairSlots;
	@Shadow
	@Final
	private ContainerLevelAccess access;
	@Unique
	private @Nullable Player swifttweaks$player;

	@Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V", at = @At("RETURN"))
	private void swifttweaks$remember(int id, Inventory inventory, ContainerLevelAccess access, CallbackInfo ci) {
		swifttweaks$player = inventory.player;
	}

	@Override
	public Grinding.@Nullable Job swifttweaks$job() {
		return Grinding.job(repairSlots.getItem(0), repairSlots.getItem(1), swifttweaks$player == null ? null : swifttweaks$player.registryAccess());
	}

	@Override
	public void swifttweaks$finish(Grinding.Job job, Player player) {
		job.pay(player);
		repairSlots.setItem(0, job.first());
		repairSlots.setItem(1, job.second());
		access.execute((level, pos) -> level.levelEvent(1042, pos, 0));
	}

	@Inject(method = "computeResult", at = @At("HEAD"), cancellable = true)
	private void swifttweaks$grind(ItemStack first, ItemStack second, CallbackInfoReturnable<ItemStack> cir) {
		Grinding.Job job = Grinding.job(first, second, swifttweaks$player == null ? null : swifttweaks$player.registryAccess());
		if (job != null) {
			cir.setReturnValue(job.result());
		}
	}

	// Shift + bấm lấy liền nhiều lần, mà game chỉ hỏi được lấy hay không ở lần đầu.
	@Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
	private void swifttweaks$mustPay(Player player, int slot, CallbackInfoReturnable<ItemStack> cir) {
		Grinding.Job job = slot == GrindstoneMenu.RESULT_SLOT ? swifttweaks$job() : null;
		if (job != null && !job.canPay(player)) {
			cir.setReturnValue(ItemStack.EMPTY);
		}
	}
}
