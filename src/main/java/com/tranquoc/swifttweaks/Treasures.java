package com.tranquoc.swifttweaks;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// Vá cho Mine Treasure (gói dữ liệu của người khác, chỉ sửa từ bên ngoài).
// Đào ra kho báu thì gói đó thả một cái đầu có dấu "treasure", nhịp sau đổi thành vỏ rương (giá giáp tàng hình + hình đầu)
// rồi mới đặt Thùng gỗ. Hai cái rơi cùng một ô (đào mạch, đổ cây gom đồ về chân) thì vỏ thứ hai không bao giờ chạy tiếp:
// không có rương, hình đè lên rương thấp hơn, mở hay đập rương vẫn còn đó. Ở đây chia mỗi kho báu một ô trống riêng,
// và dọn các vỏ đã lỡ kẹt từ trước.
public final class Treasures {
	private static final int REACH = 4;
	private static final int RESERVED_TICKS = 80; // vỏ dài nhất chạy 53 nhịp rồi mới đặt rương
	private static final int STUCK_AFTER = 20;
	// Tìm sang ngang trước, để hai rương đứng cạnh nhau chứ không chồng lên nhau.
	private static final Direction[] SIDES = {Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP, Direction.DOWN};

	private static final Map<GlobalPos, Long> reserved = new HashMap<>();
	private static final List<ItemEntity> extra = new ArrayList<>();
	private static final Set<ArmorStand> stands = new HashSet<>();

	private Treasures() {}

	static void register() {
		if (!FabricLoader.getInstance().isModLoaded("mr_mine_treasure")) {
			return;
		}
		listen();
	}

	// Tách riêng để thử tự động gọi được khi không có gói kia.
	public static void listen() {
		ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
			if (entity instanceof ItemEntity item && isTreasure(item.getItem()) && Feature.TREASURE_FIX.on()) {
				place(level, item);
			} else if (entity instanceof ArmorStand stand && stand.entityTags().contains("mt.marker")) {
				watch(stand);
				NewTreasures.appeared(level, stand);
			}
		});
		ServerEntityEvents.ENTITY_UNLOAD.register((entity, level) -> {
			if (entity instanceof ArmorStand stand) {
				stands.remove(stand);
				NewTreasures.gone(stand);
			}
		});
		ServerTickEvents.END_SERVER_TICK.register(Treasures::tick);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			reserved.clear();
			extra.clear();
			stands.clear();
			NewTreasures.clear();
		});
	}

	public static void watch(ArmorStand stand) {
		stands.add(stand);
	}

	private static boolean isTreasure(ItemStack stack) {
		if (!stack.is(Items.PLAYER_HEAD)) {
			return false;
		}
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		return data != null && data.copyTag().contains("treasure");
	}

	private static void place(ServerLevel level, ItemEntity item) {
		ItemStack stack = item.getItem();
		// Hai kho báu giống hệt nhau bị xếp chồng thì gói kia chỉ mở một.
		for (int more = stack.getCount() - 1; more > 0; more--) {
			extra.add(new ItemEntity(level, item.getX(), item.getY(), item.getZ(), stack.copyWithCount(1), 0, 0, 0));
		}
		if (stack.getCount() > 1) {
			item.setItem(stack.copyWithCount(1));
		}
		// Bạn đồng hành đào thì không có tên người chơi, gói kia bỏ luôn kho báu: ghi cho người chơi gần nhất.
		ResolvableProfile finder = item.getItem().get(DataComponents.PROFILE);
		if (finder == null || finder.name().isEmpty()) {
			Player near = level.getNearestPlayer(item, 20);
			if (near != null) {
				ItemStack named = item.getItem().copy();
				named.set(DataComponents.PROFILE, ResolvableProfile.createUnresolved(near.getGameProfile().name()));
				item.setItem(named);
			}
		}
		BlockPos origin = item.blockPosition();
		BlockPos cell = freeCell(level, origin);
		reserved.put(GlobalPos.of(level.dimension(), cell), level.getGameTime() + RESERVED_TICKS);
		if (!cell.equals(origin)) {
			item.setPos(cell.getX() + 0.5, cell.getY() + 0.25, cell.getZ() + 0.5);
			item.setDeltaMovement(Vec3.ZERO);
		}
	}

	// Chỗ cũ nếu còn trống; không thì ô gần nhất đi tới được, ưu tiên có nền đứng và không ngập nước.
	private static BlockPos freeCell(ServerLevel level, BlockPos origin) {
		if (unclaimed(level, origin)) {
			return origin;
		}
		BlockPos floating = null;
		BlockPos wet = null;
		Set<BlockPos> seen = new HashSet<>();
		ArrayDeque<BlockPos> queue = new ArrayDeque<>();
		seen.add(origin);
		queue.add(origin);
		while (!queue.isEmpty()) {
			BlockPos at = queue.poll();
			BlockState state = level.getBlockState(at);
			if (!at.equals(origin) && state.canBeReplaced() && unclaimed(level, at)) {
				if (!state.getFluidState().isEmpty()) {
					wet = wet == null ? at : wet;
				} else if (level.getBlockState(at.below()).isFaceSturdy(level, at.below(), Direction.UP)) {
					return at;
				} else if (floating == null) {
					floating = at;
				}
			}
			for (Direction side : SIDES) {
				BlockPos next = at.relative(side);
				if (next.distManhattan(origin) <= REACH && seen.add(next) && level.isLoaded(next) && level.getBlockState(next).getCollisionShape(level, next).isEmpty()) {
					queue.add(next);
				}
			}
		}
		return floating != null ? floating : wet != null ? wet : origin;
	}

	private static boolean unclaimed(ServerLevel level, BlockPos cell) {
		Long until = reserved.get(GlobalPos.of(level.dimension(), cell));
		if (until != null && until > level.getGameTime()) {
			return false;
		}
		AABB box = new AABB(cell);
		return level.getEntitiesOfClass(ArmorStand.class, box, stand -> stand.entityTags().contains("mt.marker")).isEmpty()
				&& level.getEntitiesOfClass(Player.class, box, player -> !player.isSpectator()).isEmpty();
	}

	private static void tick(MinecraftServer server) {
		NewTreasures.tick(server);
		if (!extra.isEmpty()) {
			List<ItemEntity> now = List.copyOf(extra);
			extra.clear();
			now.forEach(item -> item.level().addFreshEntity(item));
		}
		if (server.getTickCount() % 20 != 0) {
			return;
		}
		reserved.entrySet().removeIf(entry -> {
			ServerLevel level = server.getLevel(entry.getKey().dimension());
			return level == null || entry.getValue() <= level.getGameTime();
		});
		var plot = server.getScoreboard().getObjective("mt.plot");
		if (plot == null || !Feature.TREASURE_FIX.on()) {
			return;
		}
		for (ArmorStand stand : List.copyOf(stands)) {
			if (stand.tickCount >= STUCK_AFTER && !stand.isRemoved() && server.getScoreboard().getPlayerScoreInfo(stand, plot) == null) {
				List.copyOf(stand.getPassengers()).forEach(Entity::discard);
				stand.discard();
			}
		}
	}
}
