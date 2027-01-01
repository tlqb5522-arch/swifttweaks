package com.tranquoc.swifttweaks.client;

import com.tranquoc.swifttweaks.Feature;
import com.tranquoc.swifttweaks.client.mc.McHud;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.advancements.AdvancementTabType;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

// Khung Tiến trình nở theo màn hình thay vì cố định 252 × 140, nên thấy được nhiều hơn và chứa được nhiều thẻ hơn
// (game chỉ có chỗ cho 26 thẻ, thừa thì bỏ mất). Mọi số đo cũ trong màn hình của game được thay bằng số ở đây.
public final class AdvancementWindow {
	public static final int WIDTH = 252;
	public static final int HEIGHT = 140;
	private static final int TAB = 28;
	private static final int TAB_STEP = 32;
	private static final Identifier FRAME = Identifier.withDefaultNamespace("textures/gui/advancements/window.png");
	private static final int SIDE = 9;
	private static final int TOP = 18;

	private static int width = WIDTH;
	private static int height = HEIGHT;

	private AdvancementWindow() {}

	// Trả về true nếu cỡ khung đổi (phải xếp lại các thẻ).
	public static boolean fit(int screenWidth, int screenHeight) {
		int oldWidth = width;
		int oldHeight = height;
		width = WIDTH;
		height = HEIGHT;
		if (Feature.WIDE_ADVANCEMENTS.on()) {
			// Chừa chỗ cho thẻ bốn phía, tên màn hình ở trên và nút ở dưới; cỡ luôn vừa khít một số thẻ tròn.
			width = Math.max(WIDTH, (screenWidth - 2 * 34 + 4) / TAB_STEP * TAB_STEP - 4);
			height = Math.max(HEIGHT, (screenHeight - 2 * 33 - 2 * 30) / TAB * TAB);
		}
		return width != oldWidth || height != oldHeight;
	}

	public static boolean grown() {
		return width != WIDTH || height != HEIGHT;
	}

	public static int width() {
		return width;
	}

	public static int height() {
		return height;
	}

	public static int insideWidth() {
		return width - 2 * SIDE;
	}

	public static int insideHeight() {
		return height - TOP - SIDE;
	}

	public static int tabs(AdvancementTabType side) {
		return side == AdvancementTabType.ABOVE || side == AdvancementTabType.BELOW ? (width + 4) / TAB_STEP : height / TAB;
	}

	// Khung cũ cắt thành 8 mảnh, bốn góc giữ nguyên, cạnh kéo giãn.
	public static void frame(GuiGraphicsExtractor graphics, int x, int y) {
		int[] xs = {0, SIDE, width - SIDE, width};
		int[] ys = {0, TOP, height - SIDE, height};
		int[] us = {0, SIDE, WIDTH - SIDE, WIDTH};
		int[] vs = {0, TOP, HEIGHT - SIDE, HEIGHT};
		for (int i = 0; i < 9; i++) {
			int column = i % 3;
			int row = i / 3;
			if (i != 4) {
				McHud.piece(graphics, FRAME, x + xs[column], y + ys[row], xs[column + 1] - xs[column], ys[row + 1] - ys[row],
						us[column], vs[row], us[column + 1] - us[column], vs[row + 1] - vs[row]);
			}
		}
	}

	// Tiến trình cần làm nhiều việc (đủ mọi món ăn, mọi vùng sinh thái...): liệt kê việc còn thiếu trước, việc đã xong sau.
	public static void criteria(GuiGraphicsExtractor graphics, AdvancementProgress progress, boolean onRight) {
		Font font = Minecraft.getInstance().font;
		List<Component> names = names(progress.getRemainingCriteria());
		int missing = names.size();
		names.addAll(names(progress.getCompletedCriteria()));
		if (names.size() < 2) {
			return;
		}
		Component heading = Component.translatable("swifttweaks.advancement.missing", missing, names.size());
		int rows = Math.max(1, (insideHeight() - 37) / 10);
		int limit = insideWidth() / 2;
		List<Integer> columns = new ArrayList<>();
		int total = 0;
		int shown = 0;
		while (shown < names.size()) {
			int wide = 0;
			for (Component name : names.subList(shown, Math.min(names.size(), shown + rows))) {
				wide = Math.max(wide, font.width(name) + 8);
			}
			if (!columns.isEmpty() && total + wide > limit) {
				break;
			}
			columns.add(wide);
			total += wide;
			shown = Math.min(names.size(), shown + rows);
		}
		Component more = shown < names.size() ? Component.translatable("swifttweaks.advancement.more", names.size() - shown) : null;
		int panelWidth = Math.max(total, Math.max(font.width(heading), more == null ? 0 : font.width(more)) + 8) + 4;
		int panelHeight = 17 + Math.min(rows, names.size()) * 10 + (more == null ? 0 : 10);
		int left = onRight ? insideWidth() - panelWidth - 4 : 4;
		graphics.fill(left - 1, 3, left + panelWidth + 1, 5 + panelHeight, 0xFF5A5A5A);
		graphics.fill(left, 4, left + panelWidth, 4 + panelHeight, 0xF0141418);
		graphics.text(font, heading, left + 5, 8, missing == 0 ? 0xFF7FE07F : 0xFFFFD866, false);
		int x = left + 5;
		for (int i = 0; i < shown; i++) {
			if (i > 0 && i % rows == 0) {
				x += columns.get(i / rows - 1);
			}
			graphics.text(font, names.get(i), x, 20 + i % rows * 10, i < missing ? 0xFFE8E8E8 : 0xFF6FB56F, false);
		}
		if (more != null) {
			graphics.text(font, more, left + 5, 20 + rows * 10, 0xFF9A9A9A, false);
		}
	}

	private static List<Component> names(Iterable<String> criteria) {
		List<Component> names = new ArrayList<>();
		criteria.forEach(criterion -> names.add(name(criterion)));
		names.sort(Comparator.comparing(Component::getString, String.CASE_INSENSITIVE_ORDER));
		return names;
	}

	// Tên việc trong dữ liệu thường là id của vật phẩm, sinh vật, vùng sinh thái; đoán khóa dịch từ đó.
	private static Component name(String criterion) {
		Identifier id = Identifier.tryParse(criterion);
		if (id != null) {
			String path = id.getNamespace() + "." + id.getPath().replace('/', '.');
			for (String kind : new String[] {"item", "block", "entity", "biome", "effect"}) {
				if (Language.getInstance().has(kind + "." + path)) {
					return Component.translatable(kind + "." + path);
				}
			}
		}
		String plain = criterion.substring(Math.max(criterion.indexOf(':'), criterion.lastIndexOf('/')) + 1).replace('_', ' ').trim();
		return Component.literal(plain.isEmpty() ? criterion : plain.substring(0, 1).toUpperCase(Locale.ROOT) + plain.substring(1));
	}
}
