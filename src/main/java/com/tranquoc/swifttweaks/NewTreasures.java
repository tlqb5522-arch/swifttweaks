package com.tranquoc.swifttweaks;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import org.jspecify.annotations.Nullable;

// Rương riêng cho quần xã mới, dùng cùng Mine Treasure. Gói đó xếp các quần xã này vào rương "mặc định" hoặc rương của quần xã cũ.
// Vỏ rương vừa hiện ở quần xã của mình thì nhận lấy: đổi dấu quần xã trên vỏ (gói kia không còn đặt rương nữa), chờ hết hoạt ảnh
// rồi tự đặt Thùng gỗ có bảng phần thưởng ở resourcepacks/treasures (tools/treasures.py). Bậc, tỉ lệ, đếm số rương vẫn của gói kia.
public final class NewTreasures {
	public enum Place {
		SULFUR_CAVES("sulfur_caves", "sulfur_boots", 0xD8E04A, 0x9E3B2A, "block.sulfur_spike.land", ParticleTypes.SULFUR_CUBE_GOO),
		DAPPLED_FOREST("dappled_forest", "autumn_axe", 0xE68E30, 0xC0392B, "block.azalea_leaves.break", ParticleTypes.ORANGE_POPLAR_LEAVES),
		PALE_GARDEN("pale_garden", "resin_chestplate", 0xD5DAD5, 0xF07A2E, "block.resin.break", ParticleTypes.PALE_OAK_LEAVES),
		CHERRY_GROVE("cherry_grove", "petal_leggings", 0xF5A6C8, 0xFFFFFF, "block.cherry_leaves.break", ParticleTypes.CHERRY_LEAVES),
		ICE_CAVES("ice_caves", "crystal_pickaxe", 0x6FC6FF, 0xFFFFFF, "block.amethyst_block.chime", ParticleTypes.SNOWFLAKE);

		public final String id;
		public final String gear;
		public final ResourceKey<Biome> biome;
		final int color;
		final int second;
		final Identifier sound;
		final ParticleOptions petals;

		Place(String id, String gear, int color, int second, String sound, ParticleOptions petals) {
			this.id = id;
			this.gear = gear;
			this.biome = ResourceKey.create(Registries.BIOME, Identifier.withDefaultNamespace(id));
			this.color = color;
			this.second = second;
			this.sound = Identifier.withDefaultNamespace(sound);
			this.petals = petals;
		}
	}

	static final List<String> TIERS = List.of("common", "rare", "epic", "legendary");
	private static final ChatFormatting[] TIER_COLORS = {ChatFormatting.WHITE, ChatFormatting.BLUE, ChatFormatting.DARK_RED, ChatFormatting.GOLD};
	static final int[] TITLE_COLORS = {0x404040, 0x1F4FA8, 0x8A1C1C, 0x9A5B00};
	// Dấu không phải tên quần xã trên vỏ rương.
	private static final Set<String> OTHER_TAGS = Set.of("mt.marker", "mt.entity", "mt.common", "mt.rare", "mt.epic", "mt.legendary");
	private static final String OURS = "swifttweaks.treasure.";
	private static final int LEGENDARY_TICKS = 30;

	private static final Set<ArmorStand> running = new HashSet<>();

	private NewTreasures() {}

	// Phần thưởng là gói dữ liệu đi kèm, chỉ nhận lúc khởi động. Hang băng có từ 26.4.
	static void register() {
		if (FabricLoader.getInstance().isModLoaded("mr_mine_treasure")) {
			TreasureBook.listen();
		}
		if (Feature.NEW_TREASURES.on() && FabricLoader.getInstance().isModLoaded("mr_mine_treasure")) {
			pack("treasures");
			if (BuiltInRegistries.ITEM.containsKey(Identifier.withDefaultNamespace("ice_crystal"))) {
				pack("treasures_ice");
			}
		}
	}

	private static void pack(String name) {
		ResourceLoader.registerBuiltinPack(Identifier.fromNamespaceAndPath(SwiftTweaks.MOD_ID, name),
				FabricLoader.getInstance().getModContainer(SwiftTweaks.MOD_ID).orElseThrow(), PackActivationType.ALWAYS_ENABLED);
	}

	static ResourceKey<LootTable> loot(Place place, int tier) {
		return ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(SwiftTweaks.MOD_ID, "treasure/" + place.id + "/" + TIERS.get(tier)));
	}

	private static int tier(ArmorStand stand) {
		for (int i = 0; i < TIERS.size(); i++) {
			if (stand.entityTags().contains("mt." + TIERS.get(i))) {
				return i;
			}
		}
		return -1;
	}

	private static @Nullable Place place(ArmorStand stand) {
		for (Place place : Place.values()) {
			if (stand.entityTags().contains(OURS + place.id)) {
				return place;
			}
		}
		return null;
	}

	// Vỏ rương vừa nạp: mới hiện ở quần xã của mình thì nhận; đã nhận mà đang dở (thoát game giữa chừng) thì chạy tiếp.
	static void appeared(ServerLevel level, ArmorStand stand) {
		if (place(stand) != null) {
			running.add(stand);
			return;
		}
		int tier = tier(stand);
		if (tier < 0 || !Feature.NEW_TREASURES.on() || plot(level.getServer(), stand) != null) {
			return;
		}
		for (Place place : Place.values()) {
			if (level.getBiome(stand.blockPosition()).is(place.biome) && level.getServer().reloadableRegistries().lookup().lookup(Registries.LOOT_TABLE).flatMap(all -> all.get(loot(place, tier))).isPresent()) {
				for (String tag : List.copyOf(stand.entityTags())) {
					if (tag.startsWith("mt.") && !OTHER_TAGS.contains(tag)) {
						stand.removeTag(tag);
					}
				}
				stand.addTag(OURS + place.id);
				running.add(stand);
				return;
			}
		}
	}

	static void gone(ArmorStand stand) {
		running.remove(stand);
	}

	static void clear() {
		running.clear();
	}

	private static @Nullable ReadOnlyScoreInfo plot(MinecraftServer server, ArmorStand stand) {
		Objective plot = server.getScoreboard().getObjective("mt.plot");
		return plot == null ? null : server.getScoreboard().getPlayerScoreInfo(stand, plot);
	}

	// Điểm mt.plot đếm ngược tới 0. Bậc thường, hiếm, sử thi: gói kia vẫn vẽ hoạt ảnh và đếm; huyền thoại vẽ theo quần xã nên phải tự làm.
	// Đặt rương ở 1: để tới 0 mà chưa có Thùng gỗ là vỏ bị gói kia dọn mất.
	static void tick(MinecraftServer server) {
		for (ArmorStand stand : List.copyOf(running)) {
			ReadOnlyScoreInfo score = plot(server, stand);
			Place place = place(stand);
			if (stand.isRemoved() || place == null) {
				running.remove(stand);
				continue;
			}
			if (score == null) {
				continue; // lệnh thả vỏ chưa chạy xong
			}
			int left = score.value();
			ServerLevel level = (ServerLevel) stand.level();
			int tier = tier(stand);
			if (left <= 1) {
				running.remove(stand);
				if (left == 1) {
					open(level, stand, place, tier);
				}
			}
			if (tier == 3 && left >= 1) {
				swirl(level, stand, place, LEGENDARY_TICKS - left);
				server.getScoreboard().getOrCreatePlayerScore(stand, server.getScoreboard().getObjective("mt.plot")).set(left - 1);
			}
		}
	}

	private static MutableComponent name(Place place, int tier) {
		return Component.translatable("swifttweaks.treasure.name." + TIERS.get(tier), Component.translatable("biome.minecraft." + place.id));
	}

	// Tiêu đề khi mở rương chỉ rộng cỡ 160 điểm ảnh: ghi tên quần xã, bậc thì xem màu chữ.
	private static Component title(Place place, int tier) {
		return Component.translatable("swifttweaks.treasure.title", Component.translatable("biome.minecraft." + place.id)).withColor(TITLE_COLORS[tier]);
	}

	private static void open(ServerLevel level, ArmorStand stand, Place place, int tier) {
		BlockPos pos = stand.blockPosition();
		level.destroyBlock(pos, true);
		level.setBlock(pos, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP), Block.UPDATE_ALL);
		if (level.getBlockEntity(pos) instanceof BarrelBlockEntity barrel) {
			barrel.applyComponents(DataComponentMap.builder().set(DataComponents.CUSTOM_NAME, title(place, tier)).build(), DataComponentPatch.EMPTY);
			barrel.setLootTable(loot(place, tier));
			barrel.setChanged();
		}
		double x = pos.getX() + 0.5;
		double y = pos.getY() + 0.6;
		double z = pos.getZ() + 0.5;
		level.sendParticles(place.petals, x, y, z, 30 + tier * 30, 0.7, 0.7, 0.7, 0.05);
		level.sendParticles(new DustParticleOptions(place.color, 1.4F), x, y, z, 30 + tier * 20, 0.6, 0.6, 0.6, 0);
		BuiltInRegistries.SOUND_EVENT.getOptional(place.sound).ifPresent(sound -> level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.5F, 0.6F));

		// Đếm vào thành tích của người đào, như rương của gói kia.
		CustomData data = stand.getItemBySlot(EquipmentSlot.FEET).get(DataComponents.CUSTOM_DATA);
		String finder = data == null ? "" : data.copyTag().getStringOr("name", "");
		MinecraftServer server = level.getServer();
		CommandSourceStack source = server.createCommandSourceStack().withSuppressedOutput().withLevel(level).withPosition(stand.position());
		ServerPlayer player = server.getPlayerList().getPlayerByName(finder);
		if (player != null) {
			server.getCommands().performPrefixedCommand(source, "execute as " + player.getStringUUID() + " run function mt:treasure/player/update/" + TIERS.get(tier));
		}
		if (tier == 3) {
			level.sendParticles(ParticleTypes.END_ROD, x, y, z, 60, 0.2, 0.2, 0.2, 0.25);
			level.playSound(null, pos, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0F, 1.0F);
			if (player != null) {
				server.getPlayerList().broadcastSystemMessage(Component.translatable("swifttweaks.treasure.found", player.getDisplayName(), name(place, tier).withStyle(TIER_COLORS[tier])), false);
			}
			server.getCommands().performPrefixedCommand(source, "summon text_display ~ ~0.525 ~ {shadow:1b,see_through:1b,background:16762378,billboard:\"vertical\","
					+ "Tags:[\"mt.entity\",\"mt.marker\",\"mt.legendary\",\"smithed.entity\",\"smithed.strict\",\"swifttweaks.label\"],transformation:[1f,0f,0f,0f,0f,1f,0f,0.25f,0f,0f,1f,0f,0f,0f,0f,1f],brightness:{sky:10,block:10}}");
			for (Display.TextDisplay label : level.getEntitiesOfClass(Display.TextDisplay.class, new AABB(pos).inflate(1), one -> one.entityTags().contains("swifttweaks.label"))) {
				label.removeTag("swifttweaks.label");
				label.setText(name(place, tier).withColor(place.color));
				label.startRiding(stand, true, false);
			}
		}
	}

	// Ba dải màu xoắn từ ngoài vào quanh vỏ rương, kèm lá, tuyết hay chất nhầy của quần xã.
	private static void swirl(ServerLevel level, ArmorStand stand, Place place, int age) {
		double part = Math.clamp(age / (double) LEGENDARY_TICKS, 0, 1);
		for (int arm = 0; arm < 3; arm++) {
			for (int step = 0; step < 4; step++) {
				double at = part + step / 4.0 / LEGENDARY_TICKS;
				double angle = at * Math.PI * 5 + arm * Math.PI * 2 / 3;
				double radius = 1.9 - 1.5 * at;
				level.sendParticles(new DustParticleOptions(arm == 0 ? place.second : place.color, 1.1F), true, false, stand.getX() + Math.cos(angle) * radius, stand.getY() + 0.1 + at * 1.9,
						stand.getZ() + Math.sin(angle) * radius, 1, 0, 0, 0, 0);
			}
		}
		level.sendParticles(place.petals, stand.getX(), stand.getY() + 1.6, stand.getZ(), 2, 0.8, 0.3, 0.8, 0.02);
		if (age % 2 == 0) {
			BuiltInRegistries.SOUND_EVENT.getOptional(place.sound).ifPresent(sound -> level.playSound(null, stand.blockPosition(), sound, SoundSource.BLOCKS, 0.4F + (float) part, 0.5F + (float) part * 1.2F));
		}
	}
}
