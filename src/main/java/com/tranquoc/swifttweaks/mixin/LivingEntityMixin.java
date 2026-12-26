package com.tranquoc.swifttweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tranquoc.swifttweaks.Drops;
import com.tranquoc.swifttweaks.Feature;
import com.tranquoc.swifttweaks.Performance;
import com.tranquoc.swifttweaks.Travel;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@Inject(method = "onBelowWorld", at = @At("HEAD"), cancellable = true)
	private void swifttweaks$totemInTheVoid(CallbackInfo ci) {
		if ((Object) this instanceof ServerPlayer player && Travel.rescue(player)) {
			ci.cancel();
		}
	}

	// Quái ở xa đang nghỉ thì cũng khỏi tính xô đẩy với con bên cạnh.
	@Inject(method = "pushEntities", at = @At("HEAD"), cancellable = true)
	private void swifttweaks$noCrowding(CallbackInfo ci) {
		if ((Object) this instanceof Mob mob && Performance.skipThinking(mob)) {
			ci.cancel();
		}
	}

	@WrapOperation(method = "dropFromLootTable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;ZLnet/minecraft/resources/ResourceKey;Ljava/util/function/Consumer;)V",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;JLjava/util/function/Consumer;)V"))
	private void swifttweaks$everyDrop(LootTable table, LootParams params, long seed, Consumer<ItemStack> out, Operation<Void> original) {
		if (Feature.ALL_MOB_LOOT.on()) {
			java.util.Set<net.minecraft.world.item.Item> dropped = new java.util.HashSet<>();
			original.call(table, params, seed, (Consumer<ItemStack>) stack -> {
				dropped.add(stack.getItem());
				out.accept(stack);
			});
			Drops.everything((LivingEntity) (Object) this, table, params, stack -> {
				if (dropped.add(stack.getItem())) {
					out.accept(stack);
				}
			});
		} else {
			original.call(table, params, seed, out);
		}
	}
}
