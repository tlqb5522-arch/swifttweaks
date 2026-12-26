package com.tranquoc.swifttweaks;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;

// Đồ rơi: quái rơi đủ mọi món có thể rơi; Quặng vàng Nether rơi Vàng thô; gà chỉ đẻ trứng khi được cho sinh sản.
public final class Drops {
	private static final int EXTRA_ROLLS = 300; // món hiếm 2,5% có 99,95% là ra ít nhất một lần

	private Drops() {}

	static void register() {
		LootTableEvents.MODIFY_DROPS.register((table, context, drops) -> {
			if (!Feature.RAW_NETHER_GOLD.on() || Blocks.NETHER_GOLD_ORE.getLootTable().filter(table::is).isEmpty()) {
				return;
			}
			int nuggets = drops.stream().filter(s -> s.is(Items.GOLD_NUGGET)).mapToInt(ItemStack::getCount).sum();
			if (nuggets > 0) { // Mềm mại thì rơi nguyên khối, không có hạt vàng
				drops.removeIf(s -> s.is(Items.GOLD_NUGGET));
				drops.add(new ItemStack(Items.RAW_GOLD, Math.max(1, Math.round(nuggets / 4.0F)))); // trung bình 4 hạt = 1; Gia tài vẫn tính
			}
		});
	}

	// Bốc bảng đồ rơi nhiều lần, mỗi loại vật phẩm lấy lần đầu gặp. Lần bốc thật của game giữ nguyên.
	public static void everything(LivingEntity entity, LootTable table, LootParams params, Consumer<ItemStack> out) {
		if (entity instanceof Player || BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getNamespace().equals("soulfellow")) {
			return;
		}
		Set<Item> seen = new HashSet<>();
		for (int i = 0; i < EXTRA_ROLLS; i++) {
			table.getRandomItems(params, stack -> {
				if (!stack.isEmpty() && seen.add(stack.getItem())) {
					out.accept(stack);
				}
			});
		}
	}

	// Gà vừa sinh sản: ngoài gà con còn rơi 1-2 quả trứng.
	public static void breedingEggs(ServerLevel level, Chicken chicken) {
		if (Feature.CALM_CHICKENS.on()) {
			for (int i = 1 + chicken.getRandom().nextInt(2); i > 0; i--) {
				chicken.dropFromGiftLootTable(level, BuiltInLootTables.CHICKEN_LAY, chicken::spawnAtLocation);
			}
		}
	}
}
