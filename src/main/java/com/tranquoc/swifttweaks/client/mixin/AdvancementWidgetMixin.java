package com.tranquoc.swifttweaks.client.mixin;

import com.tranquoc.swifttweaks.client.AdvancementWindow;
import net.minecraft.client.gui.screens.advancements.AdvancementWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(AdvancementWidget.class)
public abstract class AdvancementWidgetMixin {
	@ModifyConstant(method = "extractHover", constant = @Constant(intValue = 113))
	private int swifttweaks$insideHeight(int old) {
		return AdvancementWindow.insideHeight();
	}
}
