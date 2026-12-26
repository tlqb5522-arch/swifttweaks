package com.tranquoc.swifttweaks.client;

import com.tranquoc.swifttweaks.Feature;
import com.tranquoc.swifttweaks.TweaksConfig;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

// Mỗi nhóm một thẻ; bật tắt từng mục, có tác dụng ngay. Mục nào mod khác đang lo thì nút mờ đi.
public final class TweaksScreen extends Screen {
	private static final int WIDTH = 196;
	private final Screen parent;
	private Feature.Group group = Feature.Group.NATURE;

	public TweaksScreen(Screen parent) {
		super(Component.literal("Swift Tweaks"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		StringWidget heading = new StringWidget(title, font);
		heading.setPosition((width - heading.getWidth()) / 2, 8);
		addRenderableWidget(heading);
		Feature.Group[] groups = Feature.Group.values();
		int tab = Math.min(80, (width - 12) / groups.length - 2);
		for (int i = 0; i < groups.length; i++) {
			Feature.Group shown = groups[i];
			Button button = Button.builder(Component.translatable("swifttweaks.group." + shown.name().toLowerCase(Locale.ROOT)), pressed -> {
				group = shown;
				rebuildWidgets();
			}).bounds((width - groups.length * (tab + 2) + 2) / 2 + i * (tab + 2), 22, tab, 20).build();
			button.active = shown != group;
			addRenderableWidget(button);
		}
		int column = Math.min(WIDTH, width / 2 - 6);
		List<Feature> features = Arrays.stream(Feature.values()).filter(f -> f.group == group).toList();
		int rows = (features.size() + 1) / 2;
		int step = Math.min(24, (height - 82) / Math.max(1, rows));
		for (int i = 0; i < features.size(); i++) {
			Feature feature = features.get(i);
			int x = width / 2 + (i < rows ? -column - 2 : 2);
			Button button = Button.builder(label(feature), pressed -> {
				TweaksConfig.set(feature, !TweaksConfig.isEnabled(feature));
				pressed.setMessage(label(feature));
			}).bounds(x, 50 + (i % rows) * step, column, Math.min(20, step - 1)).tooltip(Tooltip.create(hint(feature))).build();
			button.active = feature.replacedBy() == null;
			addRenderableWidget(button);
		}
		addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, pressed -> onClose()).bounds(width / 2 - 75, height - 26, 150, 20).build());
	}

	private static Component label(Feature feature) {
		Component state = feature.replacedBy() != null ? Component.literal(feature.replacedBy())
				: TweaksConfig.isEnabled(feature) ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF;
		return Component.translatable("options.generic_value", Component.translatable("swifttweaks.feature." + feature.key, names(feature)), state);
	}

	private static Component hint(Feature feature) {
		return feature.replacedBy() != null ? Component.translatable("swifttweaks.replaced", feature.replacedBy())
				: Component.translatable("swifttweaks.feature." + feature.key + ".hint", names(feature));
	}

	// Tên phù phép lấy từ bản dịch của game.
	private static Object[] names(Feature feature) {
		String[] ids = switch (feature) {
			case PROTECTIONS_TOGETHER -> new String[] {"protection", "fire_protection", "blast_protection", "projectile_protection"};
			case SWORD_ENCHANTMENTS_TOGETHER -> new String[] {"sharpness", "smite", "bane_of_arthropods"};
			case VOID_TRIDENT -> new String[] {"loyalty"};
			case INFINITY_WITH_MENDING -> new String[] {"infinity", "mending"};
			default -> new String[0];
		};
		return Arrays.stream(ids).map(id -> Component.translatable("enchantment.minecraft." + id)).toArray();
	}

	@Override
	public void onClose() {
		TweaksConfig.save();
		minecraft.setScreenAndShow(parent);
	}
}
