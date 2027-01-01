package com.tranquoc.swifttweaks.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.tranquoc.swifttweaks.CraftingTableEntity;
import com.tranquoc.swifttweaks.CraftingTables;
import com.tranquoc.swifttweaks.Feature;
import net.minecraft.core.BlockPos;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CraftingTableBlock.class)
public abstract class CraftingTableBlockMixin implements EntityBlock {
	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return state.is(Blocks.CRAFTING_TABLE) && Feature.CRAFTING_STAYS.replacedBy() == null ? new CraftingTableEntity(pos, state) : null;
	}

	@ModifyReturnValue(method = "getMenuProvider", at = @At("RETURN"))
	private MenuProvider swifttweaks$keepItems(MenuProvider original, BlockState state, Level level, BlockPos pos) {
		return original != null && state.is(Blocks.CRAFTING_TABLE) && Feature.CRAFTING_STAYS.replacedBy() == null ? CraftingTables.keeping(original, level, pos) : original;
	}
}
