package com.tranquoc.swifttweaks.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tranquoc.swifttweaks.CraftingTableEntity;
import com.tranquoc.swifttweaks.Feature;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

// Đồ bày trên Bàn chế tạo lơ lửng đúng ô của nó, hàng trên cùng ở phía xa người đứng gần nhất; món làm ra quay chậm ở trên.
final class CraftingTableRenderer implements BlockEntityRenderer<CraftingTableEntity, CraftingTableRenderer.State> {
	private static final float CELL = 3.0F / 16.0F;
	private static final double TURN_SPEED = 9.0;
	private final ItemModelResolver models;

	CraftingTableRenderer(BlockEntityRendererProvider.Context context) {
		models = context.itemModelResolver();
	}

	static final class State extends BlockEntityRenderState {
		final ItemStackRenderState[] items = new ItemStackRenderState[10];
		float angle;
		float time;

		State() {
			for (int i = 0; i < items.length; i++) {
				items[i] = new ItemStackRenderState();
			}
		}
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(CraftingTableEntity table, State state, float partialTicks, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
		BlockEntityRenderer.super.extractRenderState(table, state, partialTicks, camera, breaking);
		boolean shown = Feature.CRAFTING_STAYS.on() && table.getLevel() != null && !table.isEmpty();
		int seed = (int) table.getBlockPos().asLong();
		for (int i = 0; i < state.items.length; i++) {
			ItemStack stack = !shown ? ItemStack.EMPTY : i < 9 ? table.items().get(i) : table.result();
			models.updateForTopItem(state.items[i], stack, ItemDisplayContext.GROUND, table.getLevel(), null, seed + i);
		}
		if (shown) {
			// Trong lòng khối thì tối, lấy ánh sáng ở ngay phía trên.
			state.lightCoords = LightCoordsUtil.getLightCoords(table.getLevel(), table.getBlockPos().above());
			state.angle = face(table);
			state.time = Util.getMillis() % 360000L / 1000.0F;
		}
	}

	private static float face(CraftingTableEntity table) {
		Vec3 middle = Vec3.atCenterOf(table.getBlockPos());
		Player near = table.getLevel().getNearestPlayer(middle.x, middle.y, middle.z, 8.0, false);
		float wanted = Float.isNaN(table.angle) ? 0.0F : Math.round(table.angle / 90.0F) * 90.0F;
		if (near != null) {
			wanted = Math.round(Mth.atan2(near.getX() - middle.x, near.getZ() - middle.z) * Mth.RAD_TO_DEG / 90.0) * 90.0F;
		}
		long now = Util.getNanos();
		if (Float.isNaN(table.angle)) {
			table.angle = wanted;
		} else {
			double seconds = Math.clamp((now - table.lastFrame) / 1.0E9, 0.0, 0.1);
			table.angle = Mth.wrapDegrees(table.angle + Mth.wrapDegrees(wanted - table.angle) * (float) (1.0 - Math.exp(-TURN_SPEED * seconds)));
		}
		table.lastFrame = now;
		return table.angle;
	}

	@Override
	public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
		for (int i = 0; i < state.items.length; i++) {
			ItemStackRenderState item = state.items[i];
			if (item.isEmpty()) {
				continue;
			}
			pose.pushPose();
			pose.translate(0.5F, 1.0F, 0.5F);
			pose.rotateDegrees(Axis.YP, state.angle);
			if (i < 9) {
				pose.translate((i % 3 - 1) * CELL, 0.04F + 0.012F * Mth.sin(state.time * 1.8F + i), (i / 3 - 1) * CELL);
				pose.scale(0.36F, 0.36F, 0.36F);
			} else {
				pose.translate(0.0F, 0.42F + 0.02F * Mth.sin(state.time * 1.8F), 0.0F);
				pose.rotateDegrees(Axis.YP, state.time * 40.0F % 360.0F);
				pose.scale(0.8F, 0.8F, 0.8F);
			}
			item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			pose.popPose();
		}
	}
}
