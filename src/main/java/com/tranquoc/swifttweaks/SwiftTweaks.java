package com.tranquoc.swifttweaks;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Swift Tweaks: gộp nhiều tiện ích nhỏ vào một mod, mỗi mục bật tắt riêng (xem Feature).
public class SwiftTweaks implements ModInitializer {
	public static final String MOD_ID = "swifttweaks";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		TweaksConfig.load();
		Harvest.register();
		Campfires.register();
		Anvils.register();
		Drops.register();
		for (Feature feature : Feature.values()) {
			if (feature.replacedBy() != null) {
				LOGGER.info("{} is handled by {}, so it stays off here", feature.key, feature.replacedBy());
			}
		}
	}
}
