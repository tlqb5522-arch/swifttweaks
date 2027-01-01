package com.tranquoc.swifttweaks;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

// Trimlight (không bắt buộc): mẫu Người chăn nuôi cho thêm nông sản. Mod đó chỉ nghe lúc phá khối, còn thu hoạch bằng chuột phải
// thì cây không vỡ, nên phải báo cho nó biết.
final class TrimlightLink {
	private static @Nullable MethodHandle afterHarvest = find();

	private TrimlightLink() {}

	private static @Nullable MethodHandle find() {
		if (!FabricLoader.getInstance().isModLoaded("trimlight")) {
			return null;
		}
		try {
			return MethodHandles.publicLookup().findStatic(Class.forName("com.tranquoc.trimlight.TrimCompanions"), "afterHarvest",
					MethodType.methodType(void.class, ServerLevel.class, LivingEntity.class, BlockPos.class, BlockState.class, BlockEntity.class, ItemStack.class));
		} catch (ReflectiveOperationException e) {
			SwiftTweaks.LOGGER.warn("Trimlight has changed; its extra crops will not work with right-click harvesting", e);
			return null;
		}
	}

	static void harvested(ServerLevel level, LivingEntity farmer, BlockPos pos, BlockState ripe, ItemStack tool) {
		if (afterHarvest == null) {
			return;
		}
		try {
			afterHarvest.invoke(level, farmer, pos, ripe, (BlockEntity) null, tool);
		} catch (Throwable e) {
			afterHarvest = null;
			SwiftTweaks.LOGGER.warn("Trimlight could not add its extra crops", e);
		}
	}
}
