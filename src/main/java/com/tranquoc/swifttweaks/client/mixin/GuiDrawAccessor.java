package com.tranquoc.swifttweaks.client.mixin;

import net.minecraft.client.gui.render.TextureSetup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(targets = "net.minecraft.client.gui.render.GuiRenderer$Draw")
public interface GuiDrawAccessor {
	@Invoker("textureSetup")
	TextureSetup swifttweaks$textures();
}
