package com.tranquoc.swifttweaks.client;

import com.tranquoc.swifttweaks.CraftingTables;
import com.tranquoc.swifttweaks.Feature;
import com.tranquoc.swifttweaks.SwiftTweaks;
import com.tranquoc.swifttweaks.client.mc.McHud;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class SwiftTweaksClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		HudSaver.register();
		GrindCost.register();
		Zoom.register();
		InventoryMouse.register();
		FoodHints.register();
		Sparks.register();
		McHud.blockRenderer(CraftingTables.TYPE, CraftingTableRenderer::new);
		McHud.afterHotbar(Identifier.fromNamespaceAndPath(SwiftTweaks.MOD_ID, "armor"), ArmorHud::draw);
		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
			EnchantmentNotes.add(stack, lines);
			FoodHints.describe(stack, lines);
			// F3 + H: game tự ghi dòng độ bền rồi.
			if (Feature.DURABILITY_TOOLTIP.on() && !flag.isAdvanced() && Durability.shows(stack)) {
				lines.add(Component.translatable("swifttweaks.durability", Durability.left(stack), stack.getMaxDamage()).withStyle(ChatFormatting.GRAY));
			}
		});
	}
}
