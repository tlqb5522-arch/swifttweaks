package com.tranquoc.swifttweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tranquoc.swifttweaks.Drops;
import com.tranquoc.swifttweaks.Feature;
import java.util.function.Consumer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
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
