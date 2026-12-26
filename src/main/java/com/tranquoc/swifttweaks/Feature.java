package com.tranquoc.swifttweaks;

import net.fabricmc.loader.api.FabricLoader;
import org.jspecify.annotations.Nullable;

// Từng mục của mod: bật tắt riêng trong config/swifttweaks.json hoặc màn hình cấu hình (Mod Menu).
// Kèm id các mod làm việc tương tự: còn cài mod đó thì mục này tự nghỉ, khỏi chạy hai lần.
public enum Feature {
	RIGHT_CLICK_HARVEST("rightClickHarvest", "actuallyharvest", "rightclickharvest"),
	CAMPFIRE_HEALS("campfireHeals", "healingcampfire"),
	CAMPFIRE_REPELS_MONSTERS("campfireRepelsMonsters", "nohostilesaroundcampfire"),
	ANVIL_REPAIR("anvilRepair", "anvilrestoration"),
	CHEAP_ANVIL("cheapAnvil", "no-xp-anvils"),
	PROTECTIONS_TOGETHER("protectionsTogether", "mr_compatible_protectionenchantments"),
	SWORD_ENCHANTMENTS_TOGETHER("swordEnchantmentsTogether", "mr_compatible_swordenchantments"),
	INFINITY_WITH_MENDING("infinityWithMending", "mr_mending_infinitybyuiinpui"),
	PORTAL_SPREAD("portalSpread", "netherportalspread"),
	CALM_CHICKENS("calmChickens", "chicken_nerf"),
	ALL_MOB_LOOT("allMobLoot", "alllootdrops"),
	RAW_NETHER_GOLD("rawNetherGold", "mr_nether_goldoredropsrawgold"),
	DURABILITY_NUMBERS("durabilityNumbers", "showdurability"),
	DURABILITY_TOOLTIP("durabilityTooltip", "durabilitytooltip"),
	ARMOR_HUD("armorHud", "ukus-armor-hud");

	public final String key;
	private final @Nullable String replacedBy;

	Feature(String key, String... sameJob) {
		this.key = key;
		String found = null;
		for (String id : sameJob) {
			if (FabricLoader.getInstance().isModLoaded(id)) {
				found = FabricLoader.getInstance().getModContainer(id).map(m -> m.getMetadata().getName()).orElse(id);
			}
		}
		this.replacedBy = found;
	}

	// Tên mod khác đang lo việc này; null nếu không có.
	public @Nullable String replacedBy() {
		return replacedBy;
	}

	public boolean on() {
		return replacedBy == null && TweaksConfig.isEnabled(this);
	}
}
