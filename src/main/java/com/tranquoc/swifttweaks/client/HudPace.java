package com.tranquoc.swifttweaks.client;

// Quyết định khung hình nào dựng lại giao diện, khung hình nào vẽ lại bản vừa dựng. Chỉ tính toán, không đụng gì tới game.
public final class HudPace {
	private long next;

	// steady: đang chơi bình thường và có sẵn bản cũ để vẽ lại. Trả về true nếu dùng lại bản cũ được.
	public boolean reuse(long now, int perSecond, boolean steady) {
		if (steady && now < next) {
			return true;
		}
		long period = 1_000_000_000L / perSecond;
		// Cộng dồn từ mốc trước để giữ đúng nhịp; vừa bắt đầu hoặc trễ quá một nhịp thì tính lại từ bây giờ.
		next = steady && now - next < period ? next + period : now + period;
		return false;
	}
}
