package com.tranquoc.swifttweaks;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

// config/swifttweaks.json. Đổi trong màn hình cấu hình thì có tác dụng ngay; sửa file thì khởi động lại game.
public final class TweaksConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final boolean[] ENABLED = new boolean[Feature.values().length];

	// Lửa trại hồi máu trong bán kính này, chặn quái tự sinh ra trong bán kính kia (khối).
	public static int campfireHealRadius = 12;
	public static int campfireRepelRadius = 48;
	// Cổng Nether lan ra xa tối đa chừng này khối.
	public static int portalSpreadRadius = 12;

	// Mỗi lần dùng đe tốn nhiều nhất chừng này cấp.
	public static int anvilMaxLevels = 3;

	private TweaksConfig() {}

	static {
		for (Feature feature : Feature.values()) {
			ENABLED[feature.ordinal()] = byDefault(feature);
		}
	}

	// Mặc định bật hết, trừ "quái rơi đủ đồ" ở 26.3: bộ mod 26.3 trước giờ không có, bật lên thì đổi hẳn độ khó.
	private static boolean byDefault(Feature feature) {
		return feature != Feature.ALL_MOB_LOOT || !FabricLoader.getInstance().getModContainer("minecraft")
				.map(m -> m.getMetadata().getVersion().getFriendlyString()).orElse("").startsWith("26.3");
	}

	public static boolean isEnabled(Feature feature) {
		return ENABLED[feature.ordinal()];
	}

	public static void set(Feature feature, boolean enabled) {
		ENABLED[feature.ordinal()] = enabled;
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("swifttweaks.json");
	}

	public static void load() {
		if (Files.exists(file())) {
			try (Reader reader = Files.newBufferedReader(file())) {
				JsonObject json = GSON.fromJson(reader, JsonObject.class);
				if (json != null) {
					for (Feature feature : Feature.values()) {
						if (json.has(feature.key)) {
							ENABLED[feature.ordinal()] = json.get(feature.key).getAsBoolean();
						}
					}
					campfireHealRadius = number(json, "campfireHealRadius", campfireHealRadius, 48);
					campfireRepelRadius = number(json, "campfireRepelRadius", campfireRepelRadius, 128);
					portalSpreadRadius = number(json, "portalSpreadRadius", portalSpreadRadius, 32);
					anvilMaxLevels = Math.max(1, number(json, "anvilMaxLevels", anvilMaxLevels, 39));
				}
			} catch (IOException | RuntimeException e) {
				SwiftTweaks.LOGGER.warn("Could not read {}, using defaults", file(), e);
			}
		}
		save(); // ghi lại để có đủ mục mới
	}

	private static int number(JsonObject json, String key, int fallback, int max) {
		return json.has(key) ? Math.clamp(json.get(key).getAsInt(), 0, max) : fallback;
	}

	public static void save() {
		JsonObject json = new JsonObject();
		for (Feature feature : Feature.values()) {
			json.addProperty(feature.key, isEnabled(feature));
		}
		json.addProperty("campfireHealRadius", campfireHealRadius);
		json.addProperty("campfireRepelRadius", campfireRepelRadius);
		json.addProperty("portalSpreadRadius", portalSpreadRadius);
		json.addProperty("anvilMaxLevels", anvilMaxLevels);
		try (Writer writer = Files.newBufferedWriter(file())) {
			GSON.toJson(json, writer);
		} catch (IOException e) {
			SwiftTweaks.LOGGER.warn("Could not write {}", file(), e);
		}
	}
}
