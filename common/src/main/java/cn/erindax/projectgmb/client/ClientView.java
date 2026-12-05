package cn.erindax.projectgmb.client;

import cn.erindax.projectgmb.network.Network;
import cn.erindax.projectgmb.view.ViewMode;
import cn.erindax.projectgmb.view.net.ViewPayload;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;

public final class ClientView {

	@Nullable
	private static CameraType locked;
	private static boolean changed;

	private ClientView() {
	}

	public static void register() {
		Network.onClient(ViewPayload.TYPE, ClientView::handle);
		ClientEvents.DISCONNECT.register(ClientView::reset);
	}

	private static void reset(Minecraft minecraft) {
		locked = null;
		if (changed) {
			changed = false;
			minecraft.options.setCameraType(CameraType.FIRST_PERSON);
		}
	}

	public static boolean blocks(CameraType type) {
		return locked != null && type != locked;
	}

	private static void handle(ViewPayload payload) {
		Minecraft minecraft = Minecraft.getInstance();
		ViewMode mode = ViewMode.byIndex(payload.mode());
		CameraType target = mode == null ? null : cameraType(mode);
		if (payload.mode() != ViewPayload.KEEP && target == null) {
			return;
		}
		if (!payload.locked()) {
			locked = null;
		} else {
			locked = target != null ? target : minecraft.options.getCameraType();
		}
		if (target != null) {
			apply(minecraft, target);
		}
	}

	private static CameraType cameraType(ViewMode mode) {
		return switch (mode) {
			case FIRST -> CameraType.FIRST_PERSON;
			case THIRD -> CameraType.THIRD_PERSON_BACK;
			case FRONT -> CameraType.THIRD_PERSON_FRONT;
		};
	}

	private static void apply(Minecraft minecraft, CameraType target) {
		CameraType previous = minecraft.options.getCameraType();
		if (previous == target) {
			return;
		}
		minecraft.options.setCameraType(target);
		changed = true;
		if (previous.isFirstPerson() != target.isFirstPerson()) {
			minecraft.gameRenderer.checkEntityPostEffect(target.isFirstPerson() ? minecraft.getCameraEntity() : null);
		}
		minecraft.levelRenderer.needsUpdate();
	}
}
