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
	// Vùng an toàn sát lửa trại: quái vào thì cháy và bỏ chạy, quái ở ngoài không nhắm vào người ở trong (0 = tắt riêng phần này).
	public static int campfireGuardRadius = 12;
	// Cổng Nether lan ra xa tối đa chừng này khối.
	public static int portalSpreadRadius = 12;

	// Mỗi lần dùng đe tốn nhiều nhất chừng này cấp.
	public static int anvilMaxLevels = 3;
	// Thu hoạch chuột phải: chừng này phần trăm số cây cho 1 điểm kinh nghiệm (0 = không cho).
	public static int harvestXpPercent = 50;
	// Tách phù phép, xóa lời nguyền ở Đá mài: một cấp mỗi phù phép, nhiều nhất chừng này cấp (0 = miễn phí).
	public static int grindMaxLevels = 3;

	// Đi trên Đường mòn nhanh hơn chừng này phần trăm.
	public static int pathSpeedPercent = 20;
	// Cây non nằm trên đất chừng này giây thì tự bén rễ.
	public static int selfPlantingSeconds = 30;
	// Quái, thú cách mọi người chơi xa hơn chừng này khối thì bớt "suy nghĩ".
	public static int lazyMobRange = 48;
	// Vật phẩm rơi gần nhau trong tầm này (khối) thì gộp chồng; game gốc là nửa khối.
	public static double itemMergeRadius = 1.5;

	// Lúc đang chơi, giao diện dựng lại chừng này lần mỗi giây.
	public static int hudRate = 30;
	// Giữ phím phóng to thì gần lại chừng này lần (lăn chuột để chỉnh thêm).
	public static int zoomLevel = 4;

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
					campfireGuardRadius = number(json, "campfireGuardRadius", campfireGuardRadius, 48);
					portalSpreadRadius = number(json, "portalSpreadRadius", portalSpreadRadius, 32);
					pathSpeedPercent = number(json, "pathSpeedPercent", pathSpeedPercent, 100);
					selfPlantingSeconds = number(json, "selfPlantingSeconds", selfPlantingSeconds, 280);
					lazyMobRange = number(json, "lazyMobRange", lazyMobRange, 128);
					itemMergeRadius = json.has("itemMergeRadius") ? Math.clamp(json.get("itemMergeRadius").getAsDouble(), 0.5, 4.0) : itemMergeRadius;
					hudRate = Math.max(10, number(json, "hudRate", hudRate, 120));
					zoomLevel = Math.max(2, number(json, "zoomLevel", zoomLevel, 20));
					anvilMaxLevels = Math.max(1, number(json, "anvilMaxLevels", anvilMaxLevels, 39));
					harvestXpPercent = number(json, "harvestXpPercent", harvestXpPercent, 100);
					grindMaxLevels = number(json, "grindMaxLevels", grindMaxLevels, 39);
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
		json.addProperty("campfireGuardRadius", campfireGuardRadius);
		json.addProperty("portalSpreadRadius", portalSpreadRadius);
		json.addProperty("pathSpeedPercent", pathSpeedPercent);
		json.addProperty("selfPlantingSeconds", selfPlantingSeconds);
		json.addProperty("lazyMobRange", lazyMobRange);
		json.addProperty("itemMergeRadius", itemMergeRadius);
		json.addProperty("hudRate", hudRate);
		json.addProperty("zoomLevel", zoomLevel);
		json.addProperty("anvilMaxLevels", anvilMaxLevels);
		json.addProperty("harvestXpPercent", harvestXpPercent);
		json.addProperty("grindMaxLevels", grindMaxLevels);
		try (Writer writer = Files.newBufferedWriter(file())) {
			GSON.toJson(json, writer);
		} catch (IOException e) {
			SwiftTweaks.LOGGER.warn("Could not write {}", file(), e);
		}
	}
}
