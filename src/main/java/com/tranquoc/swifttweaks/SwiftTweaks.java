package com.tranquoc.swifttweaks;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Swift Tweaks: gộp nhiều tiện ích nhỏ vào một mod, mỗi mục bật tắt riêng (xem Feature).
public class SwiftTweaks implements ModInitializer {
	public static final String MOD_ID = "swifttweaks";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// Tra theo tên vì cách khai âm thanh của khối khác nhau giữa hai phiên bản game.
	static void playPlaceSound(Level level, BlockPos pos, String block) {
		BuiltInRegistries.SOUND_EVENT.getOptional(Identifier.withDefaultNamespace("block." + block + ".place")).ifPresent(sound -> level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 0.8F));
	}

	@Override
	public void onInitialize() {
		TweaksConfig.load();
		Harvest.register();
		Campfires.register();
		Anvils.register();
		Grinding.register();
		Drops.register();
		Ladders.register();
		Experience.register();
		Travel.register();
		HandRefill.register();
		Treasures.register();
		NewTreasures.register();
		Villages.register();
		Torchflower.light();
		CraftingTables.register();
		FoodSync.register();
		for (Feature feature : Feature.values()) {
			if (feature.replacedBy() != null) {
				LOGGER.info("{} is handled by {}, so it stays off here", feature.key, feature.replacedBy());
			}
		}
	}
}
