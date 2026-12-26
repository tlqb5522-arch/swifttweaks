package com.tranquoc.swifttweaks.client.mixin;

import com.tranquoc.swifttweaks.client.Durability;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExtractorMixin {
	@Inject(method = "itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V", at = @At("TAIL"))
	private void swifttweaks$durabilityNumber(Font font, ItemStack stack, int x, int y, @Nullable String countText, CallbackInfo ci) {
		Durability.drawNumber((GuiGraphicsExtractor) (Object) this, font, stack, x, y);
	}
}
