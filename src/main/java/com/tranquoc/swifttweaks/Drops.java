package com.tranquoc.swifttweaks;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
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
	// Mỗi nhịp chỉ bốc thêm trong chừng này. Cả đàn quái chết cùng lúc thì phần còn lại rơi ra ở vài nhịp sau, game khỏi khựng.
	private static final long TICK_NANOS = 5_000_000;
	private static final ArrayDeque<Runnable> waiting = new ArrayDeque<>();
	private static long spent;

	private Drops() {}

	static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			spent = 0;
			work(TICK_NANOS);
		});
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> work(Long.MAX_VALUE)); // thoát giữa chừng thì cho rơi hết, khỏi mất đồ
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			waiting.clear();
			spent = 0;
		});
		LootTableEvents.MODIFY_DROPS.register((table, context, drops) -> {
			if (!Feature.RAW_NETHER_GOLD.on() || Blocks.NETHER_GOLD_ORE.getLootTable().filter(table::is).isEmpty()) {
				return;
			}
			int nuggets = drops.stream().filter(s -> s.is(Items.GOLD_NUGGET)).mapToInt(ItemStack::getCount).sum();
			if (nuggets > 0) { // Mềm mại thì rơi nguyên khối, không có hạt vàng
				drops.removeIf(s -> s.is(Items.GOLD_NUGGET));
				drops.add(new ItemStack(Items.RAW_GOLD, rawNetherGold(nuggets)));
			}
		});
	}

	// Bốc bảng đồ rơi nhiều lần, mỗi loại vật phẩm lấy lần đầu gặp. Lần bốc thật của game giữ nguyên.
	public static void everything(LivingEntity entity, LootTable table, LootParams params, Consumer<ItemStack> out) {
		if (entity instanceof Player || BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getNamespace().equals("soulfellow")) {
			return;
		}
		waiting.add(() -> roll(table, params, out));
		work(TICK_NANOS);
	}

	private static void work(long limit) {
		while (spent < limit && !waiting.isEmpty()) {
			long start = System.nanoTime();
			waiting.poll().run();
			spent += System.nanoTime() - start;
		}
	}

	private static void roll(LootTable table, LootParams params, Consumer<ItemStack> out) {
		Set<Item> seen = new HashSet<>();
		for (int i = 0; i < EXTRA_ROLLS; i++) {
			table.getRandomItems(params, stack -> {
				if (!stack.isEmpty() && seen.add(stack.getItem())) {
					out.accept(stack);
				}
			});
		}
	}

	// Swift Guide hỏi (gọi bằng tên, đừng đổi): tỉ lệ rơi thật của một món ở quái, biết tỉ lệ trong bảng đồ rơi.
	public static float mobDropChance(EntityType<?> type, float once) {
		if (!Feature.ALL_MOB_LOOT.on() || BuiltInRegistries.ENTITY_TYPE.getKey(type).getNamespace().equals("soulfellow")) {
			return once;
		}
		return (float) (1.0 - Math.pow(1.0 - once, EXTRA_ROLLS + 1));
	}

	// Swift Guide hỏi: chừng này hạt vàng ở Quặng vàng Nether thành mấy Vàng thô; 0 nếu mục này đang tắt.
	public static int rawNetherGold(int nuggets) {
		return Feature.RAW_NETHER_GOLD.on() ? Math.max(1, Math.round(nuggets / 4.0F)) : 0; // trung bình 4 hạt = 1; Gia tài vẫn tính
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
