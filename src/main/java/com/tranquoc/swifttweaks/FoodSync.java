package com.tranquoc.swifttweaks;

import com.tranquoc.swifttweaks.mixin.FoodDataAccessor;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

// Game chỉ báo độ no bụng cho máy chơi khi máu hoặc thanh đói đổi, còn độ mệt thì không báo. Thanh đói muốn vẽ đúng thì phải gửi thêm.
public final class FoodSync {
	private static final int EVERY_TICKS = 4;
	private static final Map<ServerPlayer, State> SENT = new WeakHashMap<>();

	private FoodSync() {}

	public record State(float saturation, float exhaustion) implements CustomPacketPayload {
		public static final Type<State> TYPE = new Type<>(Identifier.fromNamespaceAndPath(SwiftTweaks.MOD_ID, "food"));
		public static final StreamCodec<RegistryFriendlyByteBuf, State> CODEC = StreamCodec.composite(ByteBufCodecs.FLOAT, State::saturation, ByteBufCodecs.FLOAT, State::exhaustion, State::new);

		@Override
		public Type<State> type() {
			return TYPE;
		}
	}

	static void register() {
		PayloadTypeRegistry.clientboundPlay().register(State.TYPE, State.CODEC);
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % EVERY_TICKS != 0 || Feature.FOOD_HINTS.replacedBy() != null) {
				return;
			}
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				State now = new State(player.getFoodData().getSaturationLevel(), ((FoodDataAccessor) player.getFoodData()).swifttweaks$getExhaustion());
				State before = SENT.get(player);
				if ((before == null || before.saturation != now.saturation || Math.abs(before.exhaustion - now.exhaustion) >= 0.05F) && ServerPlayNetworking.canSend(player, State.TYPE)) {
					SENT.put(player, now);
					ServerPlayNetworking.send(player, now);
				}
			}
		});
	}
}
