package com.tranquoc.swifttweaks.client;

import com.tranquoc.swifttweaks.Feature;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

// Phụ đề âm thanh nằm góc phải, cửa sổ nhỏ thì đè lên thanh đói. Chỉ khi chạm nhau mới đẩy cả khung lên trên.
public final class Subtitles {
	// Dòng dưới cùng của game cách đáy 30; thanh đói tới 39, bong bóng hơi tới 49, thanh nước của Soulfellow Extras thêm 10.
	private static final int LIFT = FabricLoader.getInstance().isModLoaded("soulfellow_extras") ? 32 : 22;
	private static final int HUNGER_RIGHT = 91;

	private Subtitles() {}

	// centerX: tâm khung phụ đề, mép phải cách mép màn hình 1.
	public static float lift(float centerX) {
		Minecraft mc = Minecraft.getInstance();
		if (!Feature.SUBTITLES_ABOVE.on() || mc.gameMode == null || !mc.gameMode.canHurtPlayer()) {
			return 0;
		}
		int screen = mc.getWindow().getGuiScaledWidth();
		float left = 2 * centerX - screen + 1;
		return left < screen / 2 + HUNGER_RIGHT + 2 ? LIFT : 0;
	}
}
