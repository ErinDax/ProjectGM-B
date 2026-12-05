package cn.erindax.projectgmb.view;

import cn.erindax.projectgmb.network.Network;
import cn.erindax.projectgmb.platform.ModEvents;
import cn.erindax.projectgmb.view.net.ViewPayload;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PlayerViews {

	private static final Map<UUID, ViewMode> LOCKED = new HashMap<>();

	private PlayerViews() {
	}

	public static void init() {
		Network.clientbound(ViewPayload.TYPE, ViewPayload.STREAM_CODEC);
		ModEvents.PLAYER_CHANGED_DIMENSION.register(PlayerViews::resend);
		ModEvents.PLAYER_RESPAWN.register(PlayerViews::resend);
		ModEvents.PLAYER_LEAVE.register(player -> LOCKED.remove(player.getUUID()));
		ModEvents.SERVER_STOPPED.register(server -> LOCKED.clear());
	}

	public static boolean canControl(ServerPlayer player) {
		return Network.canSend(player, ViewPayload.TYPE);
	}

	public static void set(ServerPlayer player, ViewMode mode, boolean lock) {
		UUID id = player.getUUID();
		boolean locked = lock || LOCKED.containsKey(id);
		if (locked) {
			LOCKED.put(id, mode);
		}
		Network.send(player, new ViewPayload(mode.ordinal(), locked));
	}

	public static void unlock(ServerPlayer player) {
		LOCKED.remove(player.getUUID());
		Network.send(player, ViewPayload.unlock());
	}

	private static void resend(ServerPlayer player) {
		ViewMode mode = LOCKED.get(player.getUUID());
		if (mode != null && canControl(player)) {
			Network.send(player, new ViewPayload(mode.ordinal(), true));
		}
	}
}
