package com.tranquoc.swifttweaks.client;

import com.tranquoc.swifttweaks.Feature;
import com.tranquoc.swifttweaks.FoodSync;
import com.tranquoc.swifttweaks.SwiftTweaks;
import com.tranquoc.swifttweaks.client.mc.McHud;
import com.tranquoc.swifttweaks.mixin.FoodDataAccessor;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.AtlasIds;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.objects.AtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import org.jspecify.annotations.Nullable;

// Thanh đói: viền vàng là độ no bụng còn lại, nền sáng phía sau là độ mệt (đầy thì tụt một nấc).
// Cầm đồ ăn thì phần sẽ được thêm nhấp nháy, cả trên thanh đói lẫn thanh máu. Chú thích đồ ăn có hình đùi gà và độ no bụng.
public final class FoodHints {
	private static final int ICONS = 10;
	private static final int MAX = 20;
	private static final float TIRED = 4.0F;
	private static final float FLASH = 0.65F;

	private FoodHints() {}

	static void register() {
		ClientPlayNetworking.registerGlobalReceiver(FoodSync.State.TYPE, (state, context) -> {
			FoodData food = context.player().getFoodData();
			food.setSaturation(state.saturation());
			((FoodDataAccessor) food).swifttweaks$setExhaustion(state.exhaustion());
		});
	}

	// ---- thanh đói

	public static void behindFood(GuiGraphicsExtractor graphics, Player player, int y, int right) {
		if (Feature.FOOD_HINTS.on()) {
			int width = Math.round(Math.min(1.0F, ((FoodDataAccessor) player.getFoodData()).swifttweaks$getExhaustion() / TIRED) * 81);
			if (width > 0) {
				graphics.fill(right - width, y, right, y + 9, 0x46FFFFFF);
			}
		}
	}

	public static void overFood(GuiGraphicsExtractor graphics, Player player, int y, int right) {
		if (!Feature.FOOD_HINTS.on()) {
			return;
		}
		FoodData food = player.getFoodData();
		saturation(graphics, 0.0F, food.getSaturationLevel(), y, right, 1.0F);
		FoodProperties held = held(player);
		if (held != null) {
			int level = Math.min(MAX, food.getFoodLevel() + held.nutrition());
			float alpha = flash();
			for (int i = food.getFoodLevel() / 2; i < ICONS && i * 2 < level; i++) {
				McHud.sprite(graphics, Identifier.withDefaultNamespace(i * 2 + 1 < level ? "hud/food_full" : "hud/food_half"), right - i * 8 - 9, y, 9, 9, white(alpha));
			}
			saturation(graphics, food.getSaturationLevel(), Math.min(level, food.getSaturationLevel() + held.saturation()), y, right, alpha);
		}
	}

	private static void saturation(GuiGraphicsExtractor graphics, float from, float to, int y, int right, float alpha) {
		for (int i = Mth.floor(from / 2.0F); i < ICONS && i * 2 < to; i++) {
			int quarters = Math.clamp(Mth.ceil((to / 2.0F - i) * 4.0F), 1, 4);
			McHud.sprite(graphics, Identifier.fromNamespaceAndPath(SwiftTweaks.MOD_ID, "hud/saturation_" + quarters), right - i * 8 - 9, y, 9, 9, white(alpha));
		}
	}

	// ---- thanh máu

	public static void overHearts(GuiGraphicsExtractor graphics, Player player, int left, int y, int rowHeight, float maxHealth, int health) {
		FoodProperties held = Feature.FOOD_HINTS.on() ? held(player) : null;
		if (held == null || health >= maxHealth) {
			return;
		}
		int healed = Mth.ceil(Math.min(maxHealth, player.getHealth() + healing(player.getFoodData(), held)));
		boolean hardcore = player.level().getLevelData().isHardcore();
		int color = white(flash());
		for (int i = health / 2; i * 2 < healed; i++) {
			String sprite = "hud/heart/" + (hardcore ? "hardcore_" : "") + (i * 2 + 1 < healed ? "full" : "half");
			McHud.sprite(graphics, Identifier.withDefaultNamespace(sprite), left + i % 10 * 8, y - i / 10 * rowHeight, 9, 9, color);
		}
	}

	// Ăn xong rồi đứng yên thì tự hồi được bao nhiêu máu (theo luật của FoodData).
	static float healing(FoodData now, FoodProperties eaten) {
		int food = Math.min(MAX, now.getFoodLevel() + eaten.nutrition());
		float saturation = Math.min(food, now.getSaturationLevel() + eaten.saturation());
		float exhaustion = ((FoodDataAccessor) now).swifttweaks$getExhaustion();
		float healed = 0.0F;
		while (food >= 18 && healed < 1000.0F) {
			while (exhaustion > TIRED) {
				exhaustion -= TIRED;
				if (saturation > 0.0F) {
					saturation = Math.max(0.0F, saturation - 1.0F);
				} else {
					food--;
				}
			}
			if (food >= MAX && saturation > 0.0F) {
				float spent = Math.min(saturation, 6.0F);
				healed += spent / 6.0F;
				exhaustion += spent;
			} else if (food >= 18) {
				healed += 1.0F;
				exhaustion += 6.0F;
			}
		}
		return healed;
	}

	private static @Nullable FoodProperties held(Player player) {
		for (ItemStack stack : new ItemStack[] {player.getMainHandItem(), player.getOffhandItem()}) {
			FoodProperties food = stack.get(DataComponents.FOOD);
			if (food != null) {
				return player.canEat(food.canAlwaysEat()) ? food : null;
			}
		}
		return null;
	}

	private static float flash() {
		return FLASH * (0.5F - 0.5F * Mth.cos(Util.getMillis() % 1600L / 1600.0F * Mth.TWO_PI));
	}

	private static int white(float alpha) {
		return Math.clamp(Math.round(alpha * 255.0F), 0, 255) << 24 | 0xFFFFFF;
	}

	// ---- chú thích

	static void describe(ItemStack stack, List<Component> lines) {
		FoodProperties food = Feature.FOOD_HINTS.on() ? stack.get(DataComponents.FOOD) : null;
		if (food == null) {
			return;
		}
		String hunger = harmful(stack) ? "_hunger" : "";
		MutableComponent line = Component.empty().withStyle(ChatFormatting.WHITE);
		int icons = (food.nutrition() + 1) / 2;
		if (icons > ICONS) {
			line.append(icon("food_full" + hunger)).append(Component.literal("×" + number(food.nutrition() / 2.0F)));
		} else {
			for (int i = 0; i < food.nutrition() / 2; i++) {
				line.append(icon("food_full" + hunger));
			}
			if (food.nutrition() % 2 == 1) {
				line.append(icon("food_half" + hunger));
			}
		}
		if (food.saturation() > 0.0F) {
			line.append(Component.literal(food.nutrition() > 0 ? "  +" : "+").append(number(food.saturation())).append(" ").append(Component.translatable("swifttweaks.saturation")).withStyle(ChatFormatting.GOLD));
		}
		if (food.nutrition() > 0 || food.saturation() > 0.0F) {
			lines.add(line);
		}
	}

	private static Component icon(String sprite) {
		return Component.object(new AtlasSprite(AtlasIds.GUI, Identifier.withDefaultNamespace("hud/" + sprite)));
	}

	private static String number(float value) {
		return value == Math.round(value) ? Integer.toString(Math.round(value)) : String.format(Locale.ROOT, "%.1f", value);
	}

	private static boolean harmful(ItemStack stack) {
		Consumable consumable = stack.get(DataComponents.CONSUMABLE);
		return consumable != null && consumable.onConsumeEffects().stream().anyMatch(effect -> effect instanceof ApplyStatusEffectsConsumeEffect apply
				&& apply.effects().stream().anyMatch(given -> given.getEffect().value().getCategory() == MobEffectCategory.HARMFUL));
	}
}
