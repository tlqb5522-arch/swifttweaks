package com.tranquoc.swifttweaks;

import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

// Giao dịch và làng đều là dữ liệu của game nên mỗi mục là một gói đi kèm mod (tools/villages.py sinh ra).
// Gói chỉ được nhận lúc khởi động: bật tắt xong phải mở lại game. Dân làng đã mở giao dịch thì giữ nguyên.
final class Villages {
	private Villages() {}

	static void register() {
		// Luôn đăng ký, kể cả khi tắt mục này: thế giới khác có thể vẫn dùng.
		Registry.register(BuiltInRegistries.STRUCTURE_PLACEMENT, Identifier.fromNamespaceAndPath(SwiftTweaks.MOD_ID, "one_per_area"), OnePerArea.CODEC);
		add(Feature.VILLAGE_BOOKS, "village_books");
		// Garden Delight cũ chưa có Củ cải trắng: thiếu một vật phẩm là game không mở được thế giới.
		if (FabricLoader.getInstance().getModContainer("gardendelight").flatMap(mod -> mod.findPath("assets/gardendelight/items/white_radish.json")).isPresent()) {
			add(Feature.GARDEN_BUYERS, "garden_buyers");
		}
		if (FabricLoader.getInstance().isModLoaded("repurposed_structures")) {
			add(Feature.MORE_VILLAGES, "more_villages");
		}
	}

	private static void add(Feature feature, String pack) {
		if (feature.on()) {
			ResourceLoader.registerBuiltinPack(Identifier.fromNamespaceAndPath(SwiftTweaks.MOD_ID, pack),
					FabricLoader.getInstance().getModContainer(SwiftTweaks.MOD_ID).orElseThrow(), PackActivationType.ALWAYS_ENABLED);
		}
	}
}
