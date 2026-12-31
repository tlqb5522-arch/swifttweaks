package com.tranquoc.swifttweaks;

import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

// Bảng Đá mài của game, gắn thêm bằng mixin.
public interface GrindHolder {
	Grinding.@Nullable Job swifttweaks$job();

	void swifttweaks$finish(Grinding.Job job, Player player);

	interface ResultSlot {
		boolean swifttweaks$canPay(Player player);
	}
}
