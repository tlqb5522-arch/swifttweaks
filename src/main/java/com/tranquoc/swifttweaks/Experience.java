package com.tranquoc.swifttweaks;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

// Cầm Lọ thủy tinh bấm vào Bàn phù phép: đổi kinh nghiệm lấy Lọ kinh nghiệm. Khom người thì đóng cả chồng.
public final class Experience {
	// Một lọ ném ra cho 3–11 điểm, trung bình 7; lấy 8 để không lời.
	public static final int COST = 8;

	private Experience() {}

	static void register() {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (!Feature.BOTTLE_EXPERIENCE.on() || !stack.is(Items.GLASS_BOTTLE) || player.isSpectator() || !level.getBlockState(hit.getBlockPos()).is(Blocks.ENCHANTING_TABLE)) {
				return InteractionResult.PASS;
			}
			int bottles = Math.min(player.isShiftKeyDown() ? stack.getCount() : 1, player.hasInfiniteMaterials() ? stack.getCount() : points(player) / COST);
			if (bottles < 1) {
				return InteractionResult.PASS; // hết kinh nghiệm: mở bàn như thường
			}
			if (!level.isClientSide()) {
				if (!player.hasInfiniteMaterials()) {
					player.giveExperiencePoints(-bottles * COST);
				}
				stack.consume(bottles, player);
				ItemStack filled = new ItemStack(Items.EXPERIENCE_BOTTLE, bottles);
				if (!player.getInventory().add(filled)) {
					Block.popResource(level, player.blockPosition(), filled);
				}
				level.playSound(null, hit.getBlockPos(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1.0F, 1.2F);
			}
			return InteractionResult.SUCCESS;
		});
	}

	// Tổng điểm đang có, tính từ cấp và thanh kinh nghiệm (totalExperience của game không trừ khi phù phép).
	public static int points(Player player) {
		int level = player.experienceLevel;
		double full = level <= 16 ? level * level + 6.0 * level : level <= 31 ? 2.5 * level * level - 40.5 * level + 360.0 : 4.5 * level * level - 162.5 * level + 2220.0;
		return (int) (full + Math.floor(player.experienceProgress * player.getXpNeededForNextLevel() + 0.001F));
	}
}
