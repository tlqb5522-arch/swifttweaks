package com.tranquoc.swifttweaks;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;

// Đe và phù phép: vá Cái đe nứt bằng Thỏi sắt; dùng đe không tốn kinh nghiệm (mixin AnvilMenuMixin);
// các phù phép vốn loại trừ nhau được ở chung (mixin EnchantmentMixin).
public final class Anvils {
	private Anvils() {}

	static void register() {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			ItemStack stack = player.getItemInHand(hand);
			BlockState state = level.getBlockState(hit.getBlockPos());
			if (!Feature.ANVIL_REPAIR.on() || !stack.is(Items.IRON_INGOT) || player.isSpectator() || player.isShiftKeyDown() || !player.mayBuild()) {
				return InteractionResult.PASS;
			}
			Block better = state.is(Blocks.DAMAGED_ANVIL) ? Blocks.CHIPPED_ANVIL : state.is(Blocks.CHIPPED_ANVIL) ? Blocks.ANVIL : null;
			if (better == null) {
				return InteractionResult.PASS;
			}
			if (!level.isClientSide()) {
				level.setBlock(hit.getBlockPos(), better.defaultBlockState().setValue(AnvilBlock.FACING, state.getValue(AnvilBlock.FACING)), Block.UPDATE_ALL);
				level.levelEvent(null, LevelEvent.SOUND_ANVIL_USED, hit.getBlockPos(), 0);
				stack.consume(1, player);
			}
			return InteractionResult.SUCCESS;
		});
	}

	@SafeVarargs
	private static boolean both(Holder<Enchantment> a, Holder<Enchantment> b, ResourceKey<Enchantment>... group) {
		boolean first = false;
		boolean second = false;
		for (ResourceKey<Enchantment> key : group) {
			first |= a.is(key);
			second |= b.is(key);
		}
		return first && second;
	}

	public static boolean allowTogether(Holder<Enchantment> a, Holder<Enchantment> b) {
		return !a.equals(b) && (Feature.PROTECTIONS_TOGETHER.on()
				&& both(a, b, Enchantments.PROTECTION, Enchantments.FIRE_PROTECTION, Enchantments.BLAST_PROTECTION, Enchantments.PROJECTILE_PROTECTION)
				|| Feature.SWORD_ENCHANTMENTS_TOGETHER.on() && both(a, b, Enchantments.SHARPNESS, Enchantments.SMITE, Enchantments.BANE_OF_ARTHROPODS)
				|| Feature.INFINITY_WITH_MENDING.on() && both(a, b, Enchantments.INFINITY, Enchantments.MENDING));
	}
}
