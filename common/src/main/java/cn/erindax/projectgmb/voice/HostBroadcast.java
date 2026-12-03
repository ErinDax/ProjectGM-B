package cn.erindax.projectgmb.voice;

import cn.erindax.projectgmb.Mods;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class HostBroadcast {
	private static final boolean VOICECHAT = Mods.isLoaded("voicechat");
	private static final Set<UUID> ACTIVE = ConcurrentHashMap.newKeySet();

	private HostBroadcast() {
	}

	public static void setActive(UUID playerId, boolean active) {
		if (active && VOICECHAT) {
			ACTIVE.add(playerId);
		} else {
			remove(playerId);
		}
	}

	public static boolean isActive(UUID playerId) {
		return ACTIVE.contains(playerId);
	}

	public static void remove(UUID playerId) {
		ACTIVE.remove(playerId);
		if (VOICECHAT) {
			HostVoicePlugin.closeChannel(playerId);
		}
	}

	public static void clear() {
		ACTIVE.clear();
		if (VOICECHAT) {
			HostVoicePlugin.closeAllChannels();
		}
	}
}
