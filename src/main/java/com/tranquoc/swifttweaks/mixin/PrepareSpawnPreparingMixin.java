package com.tranquoc.swifttweaks.mixin;

import com.tranquoc.swifttweaks.Performance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

// Vào thế giới: game chờ nạp xong 49 chunk quanh người chơi rồi mới cho vào. Chỉ cần 9 chunk sát người, phần còn lại nạp tiếp lúc đã vào.
@Mixin(targets = "net.minecraft.server.network.config.PrepareSpawnTask$Preparing")
public abstract class PrepareSpawnPreparingMixin {
	@ModifyArg(method = "lambda$tick$0", index = 2, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/server/level/ServerChunkCache;addTicketAndLoadWithRadius(Lnet/minecraft/server/level/TicketType;Lnet/minecraft/world/level/ChunkPos;I)Ljava/util/concurrent/CompletableFuture;"))
	private int swifttweaks$fewerChunks(int radius) {
		return Performance.spawnRadius(radius);
	}
}
