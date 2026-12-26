package com.tranquoc.swifttweaks.client.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.tranquoc.swifttweaks.client.HudSaver;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Game vẽ xong là trả lại bộ đệm đỉnh. Ở đây giữ nó tới lần dựng kế tiếp, nhờ vậy khung hình ở giữa chỉ việc vẽ lại.
@Mixin(GuiRenderer.class)
public abstract class GuiRendererMixin {
	@Shadow
	@Final
	private GuiRenderState renderState;
	@Shadow
	@Final
	private List<?> draws;
	@Shadow
	@Final
	private StagedVertexBuffer vertexBuffer;
	@Shadow
	private int firstDrawIndexAfterBlur;

	@Shadow
	private void draw() {}

	@Shadow
	public abstract void endFrame();

	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private void swifttweaks$drawAgain(CallbackInfo info) {
		if (!swifttweaks$main()) {
			return;
		}
		if (HudSaver.reusing()) {
			try {
				RenderSystem.resizeAllAutoStorageIndexBuffers();
				draw();
			} catch (RuntimeException problem) {
				HudSaver.giveUp(problem);
				swifttweaks$release();
			}
			renderState.reset();
			info.cancel();
		} else {
			HudSaver.pass();
			if (HudSaver.kept()) {
				swifttweaks$release();
			}
		}
	}

	// Có mod tự tạo bộ vẽ giao diện riêng: chỉ đụng tới bộ của game.
	@Unique
	private boolean swifttweaks$main() {
		return renderState == Minecraft.getInstance().gameRenderer.gameRenderState().guiRenderState;
	}

	// Hỏi lúc còn kịp dựng mới. Chỉ xét khung nhìn, đúng như game xét lúc vẽ: ảnh đã đóng mà khung nhìn còn mở thì vẫn dùng được
	// (ảnh ánh sáng của chữ là vậy).
	@Unique
	private boolean swifttweaks$texturesOpen() {
		for (Object draw : draws) {
			TextureSetup textures = ((GuiDrawAccessor) draw).swifttweaks$textures();
			if (swifttweaks$closed(textures.texure0()) || swifttweaks$closed(textures.texure1()) || swifttweaks$closed(textures.texure2())) {
				return false;
			}
		}
		return true;
	}

	@Unique
	private static boolean swifttweaks$closed(GpuTextureView view) {
		return view != null && view.isClosed();
	}

	@Unique
	private void swifttweaks$release() {
		HudSaver.setKept(false);
		vertexBuffer.endDraw();
		vertexBuffer.endFrame();
		draws.clear();
		endFrame();
	}

	// Giữ hay trả quyết định một lần ở đây; hai chỗ dưới làm theo. Có lớp làm mờ nền thì không giữ, vì vẽ lại là mờ chồng lên mờ.
	@WrapWithCondition(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/StagedVertexBuffer;endDraw()V"))
	private boolean swifttweaks$endDraw(StagedVertexBuffer buffer) {
		if (!swifttweaks$main()) {
			return true;
		}
		HudSaver.setKept(HudSaver.keep() && !draws.isEmpty() && firstDrawIndexAfterBlur >= draws.size());
		HudSaver.usable = this::swifttweaks$texturesOpen;
		return !HudSaver.kept();
	}

	@WrapWithCondition(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/StagedVertexBuffer;endFrame()V"))
	private boolean swifttweaks$endFrame(StagedVertexBuffer buffer) {
		return !swifttweaks$main() || !HudSaver.kept();
	}

	@WrapWithCondition(method = "render", at = @At(value = "INVOKE", target = "Ljava/util/List;clear()V"))
	private boolean swifttweaks$clear(List<?> list) {
		return !swifttweaks$main() || !HudSaver.kept();
	}
}
