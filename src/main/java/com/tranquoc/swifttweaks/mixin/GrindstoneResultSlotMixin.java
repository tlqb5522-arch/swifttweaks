package com.tranquoc.swifttweaks.mixin;

import com.tranquoc.swifttweaks.GrindHolder;
import com.tranquoc.swifttweaks.Grinding;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Ô kết quả của Đá mài: đủ cấp mới lấy được (SlotMixin hỏi), lấy xong thì trả cấp và để lại phần còn dư.
@Mixin(targets = "net.minecraft.world.inventory.GrindstoneMenu$4")
public abstract class GrindstoneResultSlotMixin implements GrindHolder.ResultSlot {
	@Shadow
	@Final
	GrindstoneMenu this$0;

	@Override
	public boolean swifttweaks$canPay(Player player) {
		Grinding.Job job = ((GrindHolder) this$0).swifttweaks$job();
		return job == null || job.canPay(player);
	}

	@Inject(method = "onTake", at = @At("HEAD"), cancellable = true)
	private void swifttweaks$pay(Player player, ItemStack taken, CallbackInfo ci) {
		Grinding.Job job = ((GrindHolder) this$0).swifttweaks$job();
		if (job != null) {
			((GrindHolder) this$0).swifttweaks$finish(job, player);
			ci.cancel();
		}
	}
}
