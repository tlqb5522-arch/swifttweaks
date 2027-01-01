package com.tranquoc.swifttweaks;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import com.tranquoc.swifttweaks.NewTreasures.Place;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreHolder;

// Cuốn sổ "Mine Treasure" (nhận cùng kho báu đầu tiên) chỉ kể các quần xã cũ. Mỗi lần mở, nối thêm vào cuối sổ các trang về rương
// của NewTreasures: mục lục bấm được, món riêng, rồi từng bậc có gì. Trang lấy từ bảng phần thưởng đang chạy nên luôn khớp,
// sổ cũ đã có trong túi cũng được thêm. Các trang gốc giữ nguyên.
public final class TreasureBook {
	private static final String TITLE = "Mine Treasure";
	private static final String AUTHOR = "Frozytime";
	private static final String FIRST = "swifttweaks_treasure_pages"; // số trang gốc của cuốn sổ
	private static final int POTION = 0x6A2A8A;
	private static final int LINES = 13;
	private static final int LINE_WIDTH = 19;

	private TreasureBook() {}

	static void listen() {
		UseItemCallback.EVENT.register((player, level, hand) -> {
			if (level instanceof ServerLevel && player instanceof ServerPlayer reader) {
				opened(reader, hand);
			}
			return InteractionResult.PASS;
		});
	}

	private static void opened(ServerPlayer player, InteractionHand hand) {
		ItemStack book = player.getItemInHand(hand);
		WrittenBookContent content = book.get(DataComponents.WRITTEN_BOOK_CONTENT);
		if (content == null || !content.author().equals(AUTHOR) || !content.title().raw().equals(TITLE)) {
			return;
		}
		int known = book.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getIntOr(FIRST, 0);
		int first = known > 0 ? Math.min(known, content.pages().size()) : content.pages().size();
		List<Component> added = Feature.NEW_TREASURES.on() ? pages(player.level().getServer(), player, first) : List.of();
		if (added.isEmpty() && known == 0) {
			return;
		}
		List<Filterable<Component>> pages = new ArrayList<>(content.pages().subList(0, first));
		added.forEach(page -> pages.add(Filterable.passThrough(page)));
		book.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(content.title(), content.author(), content.generation(), pages, content.resolved()));
		CustomData.update(DataComponents.CUSTOM_DATA, book, tag -> mark(tag, added.isEmpty() ? 0 : first));
		if (known == 0) {
			player.sendSystemMessage(Component.translatable("swifttweaks.book.added", first + 1));
		}
		// Gói mở sổ không kèm nội dung: gửi vật phẩm mới trước khi máy chơi lật sổ.
		player.containerMenu.broadcastChanges();
	}

	private static void mark(CompoundTag tag, int first) {
		if (first > 0) {
			tag.putInt(FIRST, first);
		} else {
			tag.remove(FIRST);
		}
	}

	// Các trang nối thêm; first là số trang đã có phía trước, để đường bấm nhảy đúng trang.
	public static List<Component> pages(MinecraftServer server, ServerPlayer player, int first) {
		int start = score(server, ScoreHolder.forNameOnly("#progression"), "mt.var", 500000);
		int mined = Math.max(0, score(server, player, "mt.total", start) - start);
		List<Component> out = new ArrayList<>();
		List<Place> places = new ArrayList<>();
		List<Integer> targets = new ArrayList<>();
		for (Place place : Place.values()) {
			List<Component> tiers = new ArrayList<>();
			for (int tier = 0; tier < NewTreasures.TIERS.size(); tier++) {
				tiers.addAll(tier(server, place, tier, start));
			}
			if (!tiers.isEmpty()) {
				places.add(place);
				targets.add(first + 2 + out.size());
				out.add(cover(place, first + 1));
				out.addAll(tiers);
			}
		}
		if (out.isEmpty()) {
			return out;
		}
		MutableComponent index = Component.empty().append(Component.translatable("swifttweaks.book.title").withStyle(ChatFormatting.BOLD)).append("\n\n");
		for (int i = 0; i < places.size(); i++) {
			int page = targets.get(i);
			index.append(Component.literal("• ").append(biome(places.get(i))).withStyle(style -> style.withColor(ChatFormatting.DARK_BLUE).withUnderlined(true).withClickEvent(new ClickEvent.ChangePage(page)))).append("\n");
		}
		index.append("\n").append(Component.translatable("swifttweaks.book.mined", mined).withStyle(ChatFormatting.DARK_GRAY));
		out.addFirst(index);
		return out;
	}

	private static Component biome(Place place) {
		return Component.translatable("biome.minecraft." + place.id);
	}

	private static Component cover(Place place, int index) {
		String gear = "swifttweaks.treasure." + place.gear;
		return Component.empty().append(biome(place).copy().withStyle(ChatFormatting.BOLD)).append("\n\n")
				.append(Component.translatable("swifttweaks.book.gear")).append("\n")
				.append(Component.translatable(gear).withColor(NewTreasures.TITLE_COLORS[3])).append("\n")
				.append(Component.translatable(gear + ".0")).append("\n").append(Component.translatable(gear + ".1")).append("\n\n")
				.append(Component.translatable("swifttweaks.book.index").withStyle(style -> style.withColor(ChatFormatting.DARK_BLUE).withUnderlined(true).withClickEvent(new ClickEvent.ChangePage(index))));
	}

	// Một bậc: mỗi món một dòng, dài quá thì sang trang.
	private static List<Component> tier(MinecraftServer server, Place place, int tier, int start) {
		List<Component> pages = new ArrayList<>();
		MutableComponent page = null;
		int used = 0;
		for (JsonObject entry : entries(server, place, tier)) {
			Component line = line(server, entry, start);
			int height = height(line.getString());
			if (page == null || used + height > LINES) {
				page = Component.empty().append(Component.translatable("swifttweaks.book.tier." + NewTreasures.TIERS.get(tier)).withStyle(ChatFormatting.BOLD).withColor(NewTreasures.TITLE_COLORS[tier]));
				pages.add(page);
				used = height(page.getString()) + tier / 3; // chữ đậm của bậc huyền thoại tràn hai dòng
			}
			page.append("\n").append(line);
			used += height;
		}
		return pages;
	}

	private static List<JsonObject> entries(MinecraftServer server, Place place, int tier) {
		List<JsonObject> out = new ArrayList<>();
		Identifier file = NewTreasures.loot(place, tier).identifier().withPath(path -> "loot_table/" + path + ".json");
		server.getResourceManager().getResource(file).ifPresent(resource -> {
			try (Reader reader = resource.openAsReader()) {
				for (JsonElement pool : JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("pools")) {
					pool.getAsJsonObject().getAsJsonArray("entries").forEach(entry -> out.add(entry.getAsJsonObject()));
				}
			} catch (IOException | RuntimeException e) {
				SwiftTweaks.LOGGER.warn("Could not read {}", file, e);
			}
		});
		return out;
	}

	private static Component line(MinecraftServer server, JsonObject entry, int start) {
		MutableComponent name;
		String count = "";
		boolean enchanted = false;
		if (entry.has("name")) {
			Identifier id = Identifier.parse(entry.get("name").getAsString());
			ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.getValue(id));
			name = stack.getHoverName().copy();
			if (id.getPath().startsWith("music_disc_")) {
				String song = id.getPath().substring("music_disc_".length());
				name = name.append(" " + Character.toUpperCase(song.charAt(0)) + song.substring(1));
			}
			if (entry.has("modifier")) {
				for (JsonElement element : entry.getAsJsonArray("modifier")) {
					JsonObject modifier = element.getAsJsonObject();
					switch (modifier.get("type").getAsString()) {
						case "minecraft:set_components" -> {
							DataComponentPatch.CODEC.parse(server.registryAccess().createSerializationContext(JsonOps.INSTANCE), modifier.get("components")).ifSuccess(stack::applyComponents);
							// Thuốc riêng: trỏ chuột vào là thấy tác dụng.
							name = Component.empty().append(stack.getHoverName().copy().withColor(POTION).withStyle(style -> style.withHoverEvent(new HoverEvent.ShowItem(ItemStackTemplate.fromNonEmptyStack(stack)))));
						}
						case "minecraft:set_count" -> count = count(modifier.get("count"));
						case "minecraft:enchant_with_levels" -> enchanted = true;
						default -> {}
					}
				}
			}
		} else {
			String table = entry.get("value").getAsString();
			name = table.startsWith("mt:") ? Component.translatable("swifttweaks.book.charm") : Component.translatable("swifttweaks.treasure." + table.substring(table.lastIndexOf('/') + 1));
		}
		name = name.append(count);
		if (enchanted) {
			name = name.append(" ").append(Component.translatable("swifttweaks.book.enchanted"));
		}
		int need = entry.has("condition") ? need(entry.get("condition")) - start : 0;
		if (need > 0) {
			name = name.append(" ").append(Component.translatable("swifttweaks.book.need", need / 1000).withStyle(ChatFormatting.DARK_GRAY));
		}
		return Component.literal("• ").append(name);
	}

	private static String count(JsonElement count) {
		return count.isJsonObject() ? " " + count.getAsJsonObject().get("min").getAsInt() + "-" + count.getAsJsonObject().get("max").getAsInt() : " " + count.getAsInt();
	}

	private static int need(JsonElement condition) {
		JsonObject one = condition.getAsJsonObject();
		if (one.has("terms")) {
			JsonArray terms = one.getAsJsonArray("terms");
			int most = 0;
			for (JsonElement term : terms) {
				most = Math.max(most, need(term));
			}
			return most;
		}
		JsonObject range = one.has("scores") ? one.getAsJsonObject("scores").getAsJsonObject("mt.total") : null;
		return range != null && range.has("min") ? range.get("min").getAsInt() : 0;
	}

	// Ước số dòng trên trang sổ (rộng chừng 19 chữ), ngắt theo từ như game.
	private static int height(String text) {
		int lines = 1;
		int column = 0;
		for (String word : text.split(" ")) {
			if (column > 0 && column + 1 + word.length() > LINE_WIDTH) {
				lines++;
				column = word.length();
			} else {
				column += (column > 0 ? 1 : 0) + word.length();
			}
		}
		return lines;
	}

	private static int score(MinecraftServer server, ScoreHolder holder, String name, int missing) {
		Objective objective = server.getScoreboard().getObjective(name);
		ReadOnlyScoreInfo info = objective == null ? null : server.getScoreboard().getPlayerScoreInfo(holder, objective);
		return info == null ? missing : info.value();
	}
}
