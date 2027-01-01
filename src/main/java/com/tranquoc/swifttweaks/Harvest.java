package com.tranquoc.swifttweaks;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

// Chuột phải vào cây chín: thu hoạch rồi trồng lại ngay, tốn một hạt trong số đồ rơi.
// Bỏ qua cây đã có cách hái riêng của mod (Cà chua...) và cây trồng cao hai khối.
public final class Harvest {
	private static final Map<Class<?>, Boolean> OWN_CLICK = new ConcurrentHashMap<>();

	private Harvest() {}

	static void register() {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			if (!Feature.RIGHT_CLICK_HARVEST.on() || hand != InteractionHand.MAIN_HAND || player.isSpectator() || player.isShiftKeyDown()) {
				return InteractionResult.PASS;
			}
			return harvest(level, player, hit.getBlockPos()) ? InteractionResult.SUCCESS : InteractionResult.PASS;
		});
	}

	public static boolean harvest(Level level, Player player, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		IntegerProperty age = ripeAge(state);
		if (age == null || twoBlocksTall(level, pos) || !player.mayBuild() || !level.mayInteract(player, pos)) {
			return false;
		}
		if (!(level instanceof ServerLevel server)) {
			return true; // máy chơi: vung tay, máy chủ lo phần còn lại
		}
		// Hỏi các mod bảo vệ đất như khi phá khối.
		if (!PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(level, player, pos, state, null)) {
			return false;
		}
		List<ItemStack> drops = Block.getDrops(state, server, pos, null, player, player.getMainHandItem());
		Item seed = state.getBlock().asItem();
		for (ItemStack drop : drops) {
			if (drop.is(seed)) {
				drop.shrink(1);
				break;
			}
		}
		server.setBlock(pos, state.setValue(age, 0), Block.UPDATE_ALL);
		if (!player.hasInfiniteMaterials()) {
			TrimlightLink.harvested(server, player, pos, state, player.getMainHandItem());
		}
		// Từ 26.x mã PARTICLES_DESTROY_BLOCK chỉ có hạt, không có tiếng.
		server.levelEvent(null, LevelEvent.PARTICLES_AND_SOUND_DESTROY_BLOCK, pos, Block.getId(state));
		for (ItemStack drop : drops) {
			if (!drop.isEmpty()) {
				Block.popResource(server, pos, drop);
			}
		}
		if (server.getRandom().nextInt(100) < TweaksConfig.harvestXpPercent) {
			ExperienceOrb.award(server, Vec3.atCenterOf(pos), 1);
		}
		return true;
	}

	// Cây trồng cao hai khối kiểu riêng (Ngô, Chuối...): hái một nửa sẽ lệch nhau, để người chơi phá như thường.
	private static boolean twoBlocksTall(Level level, BlockPos pos) {
		return level.getBlockState(pos.above()).getBlock() instanceof CropBlock || level.getBlockState(pos.below()).getBlock() instanceof CropBlock;
	}

	// Thuộc tính tuổi nếu cây đã chín và mod này được hái; null nếu không.
	private static @Nullable IntegerProperty ripeAge(BlockState state) {
		Block block = state.getBlock();
		boolean crop = block instanceof CropBlock c && c.isMaxAge(state);
		if (!crop && !(block instanceof NetherWartBlock) && !(block instanceof CocoaBlock)) {
			return null;
		}
		if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) || OWN_CLICK.computeIfAbsent(block.getClass(), Harvest::hasOwnClick)) {
			return null;
		}
		for (Property<?> property : state.getProperties()) {
			if (property instanceof IntegerProperty age && property.getName().equals("age")) {
				boolean ripe = crop || state.getValue(age) >= age.getPossibleValues().stream().mapToInt(Integer::intValue).max().orElse(0);
				return ripe && state.getValue(age) > 0 ? age : null;
			}
		}
		return null;
	}

	// Khối tự viết hành động chuột phải (useWithoutItem / useItemOn) thì để nó tự lo.
	private static boolean hasOwnClick(Class<?> type) {
		for (Class<?> c = type; c != null && c != CropBlock.class && c != NetherWartBlock.class && c != CocoaBlock.class; c = c.getSuperclass()) {
			for (var method : c.getDeclaredMethods()) {
				if (method.getName().equals("useWithoutItem") || method.getName().equals("useItemOn")) {
					return true;
				}
			}
		}
		return false;
	}
}
