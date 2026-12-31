package com.tranquoc.swifttweaks;

import java.util.List;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.Nullable;

// Đá mài làm thêm hai việc, tốn vài cấp kinh nghiệm (mixin GrindstoneMenuMixin):
// - Món có phù phép + Sách: phù phép chuyển hết sang sách, món đồ còn nguyên. Sách nhiều phù phép + Sách: tách phù phép đầu tiên ra.
// - Món có lời nguyền + Mảnh thạch anh tím: xóa lời nguyền, phù phép khác giữ nguyên. Đồ đang mặc bị dính chặt thì khom người,
//   cầm Mảnh thạch anh tím bấm vào Đá mài.
public final class Grinding {
	private static final List<EquipmentSlot> WORN = List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);

	// Kết quả, số cấp phải trả, và thứ còn lại ở hai ô đầu vào.
	public record Job(ItemStack result, int levels, ItemStack first, ItemStack second) {
		public boolean canPay(Player player) {
			return player.hasInfiniteMaterials() || player.experienceLevel >= levels;
		}

		public void pay(Player player) {
			if (!player.hasInfiniteMaterials() && levels > 0) {
				player.giveExperienceLevels(-levels);
			}
		}
	}

	private Grinding() {}

	static void register() {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			ItemStack shard = player.getItemInHand(hand);
			if (!Feature.GRIND_CURSES.on() || !isShard(shard) || !player.isShiftKeyDown() || player.isSpectator() || !level.getBlockState(hit.getBlockPos()).is(Blocks.GRINDSTONE)) {
				return InteractionResult.PASS;
			}
			for (EquipmentSlot slot : WORN) {
				ItemStack worn = player.getItemBySlot(slot);
				int curses = curses(worn);
				if (curses == 0) {
					continue;
				}
				Job job = new Job(uncursed(worn), price(curses), ItemStack.EMPTY, ItemStack.EMPTY);
				if (!level.isClientSide()) {
					if (job.canPay(player)) {
						job.pay(player);
						shard.consume(1, player);
						player.setItemSlot(slot, job.result);
						level.levelEvent(null, 1042, hit.getBlockPos(), 0);
						player.sendOverlayMessage(Component.translatable("swifttweaks.grind.uncursed", job.result.getHoverName()));
					} else {
						player.sendOverlayMessage(Component.translatable("swifttweaks.grind.need", job.levels));
					}
				}
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.PASS;
		});
	}

	// Hai ô để theo thứ tự nào cũng được. null = để game tự lo như thường.
	public static @Nullable Job job(ItemStack first, ItemStack second, HolderLookup.@Nullable Provider registries) {
		if (first.isEmpty() || second.isEmpty()) {
			return null;
		}
		boolean toolFirst = second.is(Items.BOOK) || second.is(Items.AMETHYST_SHARD);
		ItemStack item = toolFirst ? first : second;
		ItemStack tool = toolFirst ? second : first;
		if (item.getCount() != 1) {
			return null;
		}
		ItemStack result;
		ItemStack left;
		int count;
		if (isShard(tool)) {
			count = curses(item);
			if (!Feature.GRIND_CURSES.on() || count == 0) {
				return null;
			}
			result = uncursed(item);
			left = ItemStack.EMPTY;
		} else if (isBlankBook(tool) && Feature.GRIND_TO_BOOK.on()) {
			ItemEnchantments all = EnchantmentHelper.getEnchantmentsForCrafting(item);
			List<Holder<Enchantment>> good = all.keySet().stream().filter(one -> !one.is(EnchantmentTags.CURSE)).toList();
			boolean book = item.is(Items.ENCHANTED_BOOK);
			// Sách chỉ có một phù phép thì không có gì để tách.
			if (good.isEmpty() || book && all.size() < 2) {
				return null;
			}
			List<Holder<Enchantment>> moved = book ? List.of(topmost(good, registries)) : good;
			count = moved.size();
			result = new ItemStack(Items.ENCHANTED_BOOK);
			EnchantmentHelper.updateEnchantments(result, to -> moved.forEach(one -> to.set(one, all.getLevel(one))));
			left = item.copy();
			ItemEnchantments kept = EnchantmentHelper.updateEnchantments(left, from -> from.removeIf(moved::contains));
			if (!book) {
				// Như đá mài thường: món đồ hết tiếng "đã sửa nhiều lần".
				int repairCost = 0;
				for (int i = 0; i < kept.size(); i++) {
					repairCost = AnvilMenu.calculateIncreasedRepairCost(repairCost);
				}
				left.set(DataComponents.REPAIR_COST, repairCost);
			}
		} else {
			return null;
		}
		ItemStack rest = tool.copyWithCount(tool.getCount() - 1);
		return new Job(result, price(count), toolFirst ? left : rest, toolFirst ? rest : left);
	}

	// Đồ mà ô của Đá mài nhận thêm.
	public static boolean accepts(ItemStack stack) {
		return Feature.GRIND_TO_BOOK.on() && isBlankBook(stack) || Feature.GRIND_CURSES.on() && isShard(stack);
	}

	private static boolean isShard(ItemStack stack) {
		return stack.is(Items.AMETHYST_SHARD);
	}

	private static boolean isBlankBook(ItemStack stack) {
		return stack.is(Items.BOOK) && !EnchantmentHelper.hasAnyEnchantments(stack);
	}

	private static int price(int enchantments) {
		return Math.min(enchantments, TweaksConfig.grindMaxLevels);
	}

	private static int curses(ItemStack stack) {
		return stack.isEmpty() ? 0 : (int) EnchantmentHelper.getEnchantmentsForCrafting(stack).keySet().stream().filter(one -> one.is(EnchantmentTags.CURSE)).count();
	}

	private static ItemStack uncursed(ItemStack stack) {
		ItemStack clean = stack.copy();
		ItemEnchantments left = EnchantmentHelper.updateEnchantments(clean, all -> all.removeIf(one -> one.is(EnchantmentTags.CURSE)));
		return clean.is(Items.ENCHANTED_BOOK) && left.isEmpty() ? clean.transmuteCopy(Items.BOOK) : clean;
	}

	// Phù phép đứng đầu trong chú thích của sách, để người chơi biết trước cái nào sẽ được tách.
	private static Holder<Enchantment> topmost(List<Holder<Enchantment>> choices, HolderLookup.@Nullable Provider registries) {
		if (registries != null) {
			var order = registries.lookupOrThrow(Registries.ENCHANTMENT).get(EnchantmentTags.TOOLTIP_ORDER);
			if (order.isPresent()) {
				for (Holder<Enchantment> one : order.get()) {
					if (choices.contains(one)) {
						return one;
					}
				}
			}
		}
		return choices.getFirst();
	}
}
