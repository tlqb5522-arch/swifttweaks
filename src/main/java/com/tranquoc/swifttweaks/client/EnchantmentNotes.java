package com.tranquoc.swifttweaks.client;

import com.tranquoc.swifttweaks.Feature;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.jspecify.annotations.Nullable;

// Dưới tên mỗi phù phép có một dòng nói nó làm gì. Lời lấy theo khóa dịch "<khóa tên phù phép>.desc" mà nhiều mod cùng dùng,
// nên phù phép của mod khác và gói Việt hoá có sẵn lời thì hiện luôn.
final class EnchantmentNotes {
	private EnchantmentNotes() {}

	static void add(ItemStack stack, List<Component> lines) {
		if (Feature.ENCHANTMENT_DESCRIPTIONS.on()) {
			add(stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY), lines);
			add(stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY), lines);
		}
	}

	private static void add(ItemEnchantments enchantments, List<Component> lines) {
		for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
			String note = note(entry.getKey());
			int at = note == null ? -1 : lines.indexOf(Enchantment.getFullname(entry.getKey(), entry.getIntValue()));
			if (at >= 0) {
				lines.add(at + 1, Component.literal(" ").append(Component.translatable(note)).withStyle(ChatFormatting.DARK_GRAY));
			}
		}
	}

	private static @Nullable String note(Holder<Enchantment> enchantment) {
		String byId = enchantment.unwrapKey().map(key -> first(key.identifier().toLanguageKey("enchantment"))).orElse(null);
		return byId == null && enchantment.value().description().getContents() instanceof TranslatableContents name ? first(name.getKey()) : byId;
	}

	private static @Nullable String first(String key) {
		for (String ending : new String[] {".desc", ".description", ".info"}) {
			if (Language.getInstance().has(key + ending)) {
				return key + ending;
			}
		}
		return null;
	}
}
