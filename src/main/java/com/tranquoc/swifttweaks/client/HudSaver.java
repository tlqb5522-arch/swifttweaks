package com.tranquoc.swifttweaks.client;

import com.mojang.blaze3d.platform.Window;
import com.tranquoc.swifttweaks.Feature;
import com.tranquoc.swifttweaks.SwiftTweaks;
import com.tranquoc.swifttweaks.TweaksConfig;
import java.util.function.BooleanSupplier;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

// Lúc đang chơi, thanh đồ, máu, bản đồ nhỏ... chỉ dựng lại vài chục lần mỗi giây. Các khung hình ở giữa vẽ lại đúng các đỉnh đã đưa
// lên card đồ họa, nên hình không đổi mà CPU khỏi sắp xếp lại cả giao diện. Mở màn hình nào lên thì dựng đủ như thường.
public final class HudSaver {
	private static final HudPace PACE = new HudPace();
	private static boolean broken;
	// Khung hình này: có được giữ lại bản vừa dựng không, có đang vẽ lại bản cũ không.
	private static boolean keep;
	private static boolean reusing;
	// Card đồ họa đang giữ một bản dùng lại được.
	private static boolean kept;
	// Bản đang giữ còn vẽ lại được không: có mod vừa đóng một ảnh trong đó thì phải dựng mới.
	public static BooleanSupplier usable = () -> false;
	private static boolean everyFrame;
	private static int passes;
	private static ClientLevel level;
	private static int width;
	private static int height;
	private static int scale;

	private HudSaver() {}

	// Mod khác có hình dính vào cảnh vật (điểm đánh dấu...) gọi cái này lúc vẽ để khung hình sau vẫn dựng đủ.
	static void register() {
		FabricLoader.getInstance().getObjectShare().put("swifttweaks:hud_every_frame", (Runnable) () -> everyFrame = true);
	}

	// Gọi đầu mỗi khung hình. true = khỏi dựng giao diện, dùng lại bản cũ.
	public static boolean reuse(Minecraft minecraft, boolean inWorld) {
		Window window = minecraft.getWindow();
		boolean same = level == minecraft.level && width == window.getWidth() && height == window.getHeight() && scale == window.getGuiScale();
		level = minecraft.level;
		width = window.getWidth();
		height = window.getHeight();
		scale = window.getGuiScale();
		keep = !broken && Feature.HUD_SAVER.on() && inWorld && !everyFrame && minecraft.gui.screen() == null && minecraft.gui.overlay() == null;
		everyFrame = false;
		passes = 0;
		reusing = PACE.reuse(System.nanoTime(), TweaksConfig.hudRate, keep && kept && same && usable.getAsBoolean());
		return reusing;
	}

	public static boolean reusing() {
		return reusing;
	}

	// Mod khác vẽ thêm một lượt giao diện nữa trong cùng khung hình thì bản giữ lại sẽ thiếu: khỏi giữ.
	public static void pass() {
		if (++passes > 1) {
			keep = false;
		}
	}

	public static boolean keep() {
		return keep;
	}

	public static boolean kept() {
		return kept;
	}

	public static void setKept(boolean now) {
		kept = now;
	}

	// Có gì trục trặc thì thôi hẳn tới lần mở game sau, giao diện về như cũ.
	public static void giveUp(Throwable problem) {
		broken = true;
		SwiftTweaks.LOGGER.error("HUD saver turned itself off", problem);
	}
}
