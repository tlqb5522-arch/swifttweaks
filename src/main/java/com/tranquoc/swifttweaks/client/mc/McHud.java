package com.tranquoc.swifttweaks.client.mc;

import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

// Chỗ khác nhau giữa 26.3 và 26.4 (mỗi nhánh giữ bản riêng, xem .gitattributes).
public final class McHud {
	private McHud() {}

	public static void afterHotbar(Identifier id, Consumer<GuiGraphicsExtractor> draw) {
		HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, id, draw::accept);
	}

	public static void sprite(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height, int color) {
		graphics.blitSprite(GuiPipeline.TEXTURED, sprite, x, y, width, height, color);
	}

	// Một mảnh của ảnh 256 × 256, kéo giãn cho vừa chỗ.
	public static void piece(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, int width, int height, int u, int v, int uWidth, int vHeight) {
		graphics.blit(GuiPipeline.TEXTURED, texture, x, y, u, v, width, height, uWidth, vHeight, 256, 256);
	}

	@SuppressWarnings("unchecked")
	public static <T extends BlockEntity, S extends BlockEntityRenderState> void blockRenderer(BlockEntityType<T> type, BlockEntityRendererProvider<T, S> renderer) {
		BlockEntityRenderers.register((WritableRegistry<BlockEntityRendererProvider<?, ?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, type, renderer);
	}

	// Vẽ thêm lên một màn hình, trên các ô nhưng dưới chú thích vật phẩm.
	public static void onScreen(Screen screen, Consumer<GuiGraphicsExtractor> draw) {
		ScreenEvents.afterForeground(screen).register((shown, graphics) -> draw.accept(graphics));
	}
}
