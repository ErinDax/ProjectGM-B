package cn.erindax.projectgmb.music;

import cn.erindax.projectgmb.item.MusicNoteItem;
import net.minecraft.nbt.CompoundTag;

public record MusicBlock(String track, int range, boolean loop) {

	private static final String TAG_TRACK = "Track";
	private static final String TAG_RANGE = "Range";
	private static final String TAG_LOOP = "Loop";

	public CompoundTag save() {
		CompoundTag tag = new CompoundTag();
		tag.putString(TAG_TRACK, track);
		tag.putInt(TAG_RANGE, range);
		tag.putBoolean(TAG_LOOP, loop);
		return tag;
	}

	public static MusicBlock load(CompoundTag tag) {
		return new MusicBlock(tag.getString(TAG_TRACK), MusicNoteItem.clampRange(tag.getInt(TAG_RANGE)),
			tag.getBoolean(TAG_LOOP));
	}
}
