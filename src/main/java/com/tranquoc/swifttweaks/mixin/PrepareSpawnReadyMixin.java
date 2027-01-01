package com.tranquoc.swifttweaks.mixin;

import com.tranquoc.swifttweaks.Performance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

// Đi cùng PrepareSpawnPreparingMixin: chỉ giữ và chờ đúng những chunk đã nạp ở đó.
@Mixin(targets = "net.minecraft.server.network.config.PrepareSpawnTask$Ready")
public abstract class PrepareSpawnReadyMixin {
	@ModifyArg(method = "keepAlive", index = 2, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/server/level/ServerChunkCache;addTicketWithRadius(Lnet/minecraft/server/level/TicketType;Lnet/minecraft/world/level/ChunkPos;I)V"))
	private int swifttweaks$keepFewer(int radius) {
		return Performance.spawnRadius(radius);
	}

	@ModifyArg(method = "spawn", index = 1, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/server/level/ServerLevel;waitForEntities(Lnet/minecraft/world/level/ChunkPos;I)V"))
	private int swifttweaks$waitForFewer(int radius) {
		return Performance.spawnRadius(radius);
	}
}
