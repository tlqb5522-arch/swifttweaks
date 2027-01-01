package com.tranquoc.swifttweaks;

import net.fabricmc.loader.api.FabricLoader;
import org.jspecify.annotations.Nullable;

// Từng mục của mod: bật tắt riêng trong config/swifttweaks.json hoặc màn hình cấu hình (Mod Menu).
// Kèm id các mod làm việc tương tự: còn cài mod đó thì mục này tự nghỉ, khỏi chạy hai lần.
public enum Feature {
	RIGHT_CLICK_HARVEST(Group.NATURE, "rightClickHarvest", "actuallyharvest", "rightclickharvest"),
	CAMPFIRE_HEALS(Group.SURVIVAL, "campfireHeals", "healingcampfire"),
	CAMPFIRE_REPELS_MONSTERS(Group.SURVIVAL, "campfireRepelsMonsters", "nohostilesaroundcampfire"),
	ANVIL_REPAIR(Group.ITEMS, "anvilRepair", "anvilrestoration"),
	CHEAP_ANVIL(Group.ITEMS, "cheapAnvil", "no-xp-anvils"),
	PROTECTIONS_TOGETHER(Group.ITEMS, "protectionsTogether", "mr_compatible_protectionenchantments"),
	SWORD_ENCHANTMENTS_TOGETHER(Group.ITEMS, "swordEnchantmentsTogether", "mr_compatible_swordenchantments"),
	INFINITY_WITH_MENDING(Group.ITEMS, "infinityWithMending", "mr_mending_infinitybyuiinpui"),
	PORTAL_SPREAD(Group.NATURE, "portalSpread", "netherportalspread"),
	CALM_CHICKENS(Group.NATURE, "calmChickens", "chicken_nerf"),
	ALL_MOB_LOOT(Group.ITEMS, "allMobLoot", "alllootdrops"),
	RAW_NETHER_GOLD(Group.ITEMS, "rawNetherGold", "mr_nether_goldoredropsrawgold"),
	DURABILITY_NUMBERS(Group.SCREEN, "durabilityNumbers", "showdurability"),
	DURABILITY_TOOLTIP(Group.SCREEN, "durabilityTooltip", "durabilitytooltip"),
	ARMOR_HUD(Group.SCREEN, "armorHud", "ukus-armor-hud"),

	// 0.2.0
	SAFE_FARMLAND(Group.NATURE, "safeFarmland", "refinedtweaks"),
	SELF_PLANTING(Group.NATURE, "selfPlanting", "refinedtweaks"),
	DROP_LADDER(Group.SURVIVAL, "dropLadder"),
	PATH_SPEED(Group.SURVIVAL, "pathSpeed", "pathfinder"),
	DOUBLE_DOORS(Group.SURVIVAL, "doubleDoors", "doubledoors", "refinedtweaks"),
	VOID_TOTEM(Group.SURVIVAL, "voidTotem"),
	SLEEP_HEALS(Group.SURVIVAL, "sleepHeals"),
	VOID_TRIDENT(Group.ITEMS, "voidTrident"),
	BOTTLE_EXPERIENCE(Group.ITEMS, "bottleExperience", "refinedtweaks"),
	HAND_REFILL(Group.ITEMS, "handRefill", "stackrefill"),
	CUT_THROUGH(Group.SURVIVAL, "cutThrough", "cutthrough"),
	LAZY_MOBS(Group.PERFORMANCE, "lazyMobs"),
	ITEM_MERGING(Group.PERFORMANCE, "itemMerging"),
	ARROW_CLEANUP(Group.PERFORMANCE, "arrowCleanup"),
	LOAD_GUARD(Group.PERFORMANCE, "loadGuard", "servercore"),

	// 0.3.0
	HUD_SAVER(Group.PERFORMANCE, "hudSaver", "exordium"),

	// 0.3.3
	TREASURE_FIX(Group.ITEMS, "treasureFix"),

	// 0.3.4
	SUBTITLES_ABOVE(Group.SCREEN, "subtitlesAbove"),

	// 0.4.0
	VILLAGE_BOOKS(Group.VILLAGE, "villageBooks"),
	GARDEN_BUYERS(Group.VILLAGE, "gardenBuyers"),
	MORE_VILLAGES(Group.VILLAGE, "moreVillages"),

	// 0.5.0
	GRIND_TO_BOOK(Group.ITEMS, "grindToBook", "grindenchantments"),
	GRIND_CURSES(Group.ITEMS, "grindCurses"),

	// 0.6.0
	NEW_TREASURES(Group.ITEMS, "newTreasures"),

	// 0.7.0: thay sáu mod nhỏ nữa
	ENCHANTMENT_DESCRIPTIONS(Group.SCREEN, "enchantmentDescriptions", "enchdesc"),
	ZOOM(Group.SCREEN, "zoom", "zoomify", "ok_zoomer", "logical_zoom"),
	INVENTORY_MOUSE(Group.ITEMS, "inventoryMouse", "mousetweaks"),
	ORB_MERGING(Group.PERFORMANCE, "orbMerging", "clumps"),
	FAST_JOIN(Group.PERFORMANCE, "fastJoin", "ksyxis"),
	GLOWING_TORCHFLOWER(Group.NATURE, "glowingTorchflower", "glowing-torchflower"),

	// 0.8.0: thay bốn mod nữa
	CRAFTING_STAYS(Group.ITEMS, "craftingStays", "visualworkbench"),
	FOOD_HINTS(Group.SCREEN, "foodHints", "appleskin"),
	WIDE_ADVANCEMENTS(Group.SCREEN, "wideAdvancements", "betteradvancements"),
	MORE_PARTICLES(Group.SCREEN, "moreParticles", "visuality");

	// Mỗi nhóm một thẻ trong màn hình cấu hình.
	public enum Group {
		NATURE, SURVIVAL, ITEMS, VILLAGE, SCREEN, PERFORMANCE
	}


	public final Group group;
	public final String key;
	private final @Nullable String replacedBy;

	Feature(Group group, String key, String... sameJob) {
		this.group = group;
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
