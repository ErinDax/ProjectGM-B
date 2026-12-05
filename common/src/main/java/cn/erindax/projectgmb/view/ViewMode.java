package cn.erindax.projectgmb.view;

import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public enum ViewMode {
	FIRST("first"),
	THIRD("third"),
	FRONT("front");

	private final String id;

	ViewMode(String id) {
		this.id = id;
	}

	public String id() {
		return id;
	}

	public Component label() {
		return Component.translatable("commands.projectgm_b.view.mode." + id);
	}

	@Nullable
	public static ViewMode byIndex(int index) {
		ViewMode[] values = values();
		return index >= 0 && index < values.length ? values[index] : null;
	}
}
