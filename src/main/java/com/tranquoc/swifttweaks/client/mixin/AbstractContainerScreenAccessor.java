package com.tranquoc.swifttweaks.client.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
	@Accessor("leftPos")
	int swifttweaks$left();

	@Accessor("topPos")
	int swifttweaks$top();

	@Accessor("isQuickCrafting")
	void swifttweaks$setQuickCrafting(boolean quickCrafting);

	@Accessor("skipNextRelease")
	void swifttweaks$setSkipNextRelease(boolean skip);
}
