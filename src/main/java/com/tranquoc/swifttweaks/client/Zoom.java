package com.tranquoc.swifttweaks.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.tranquoc.swifttweaks.Feature;
import com.tranquoc.swifttweaks.SwiftTweaks;
import com.tranquoc.swifttweaks.TweaksConfig;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;

// Giữ phím (mặc định C) để nhìn gần lại; lăn chuột trong lúc giữ để chỉnh thêm.
public final class Zoom {
	private static final float STEP = 1.25F;
	private static final float MIN = 1.5F;
	private static final float MAX = 40.0F;
	// Càng lớn thì gần lại càng nhanh; chừng 0,3 giây là tới nơi.
	private static final double SPEED = 14.0;

	private static @Nullable KeyMapping key;
	private static float wanted;
	private static float factor = 1.0F;
	private static long last;

	private Zoom() {}

	static void register() {
		// Mod phóng to khác còn đó thì thôi, khỏi giành phím C.
		if (Feature.ZOOM.replacedBy() == null) {
			KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(SwiftTweaks.MOD_ID, "main"));
			key = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.swifttweaks.zoom", InputConstants.KEY_C, category));
		}
	}

	private static boolean held() {
		return key != null && key.isDown() && Feature.ZOOM.on() && Minecraft.getInstance().gui.screen() == null;
	}

	// Gọi một lần mỗi khung hình: nhích dần tới mức đang muốn.
	public static float nextFrame() {
		long now = Util.getNanos();
		double seconds = Math.clamp((now - last) / 1.0E9, 0.0, 0.1);
		last = now;
		if (held()) {
			if (wanted == 0.0F) {
				wanted = TweaksConfig.zoomLevel;
			}
		} else {
			wanted = 0.0F;
		}
		double target = Math.log(wanted == 0.0F ? 1.0 : wanted);
		double current = Math.log(factor);
		double next = target + (current - target) * Math.exp(-SPEED * seconds);
		factor = Math.abs(next - target) < 0.002 ? (float) Math.exp(target) : (float) Math.exp(next);
		return factor;
	}

	public static float factor() {
		return factor;
	}

	// Đang phóng to thì lăn chuột chỉnh độ gần, không đổi ô đang cầm.
	public static boolean scroll(double amount) {
		if (wanted == 0.0F || !held() || amount == 0.0) {
			return false;
		}
		wanted = Math.clamp(amount > 0.0 ? wanted * STEP : wanted / STEP, MIN, MAX);
		return true;
	}
}
