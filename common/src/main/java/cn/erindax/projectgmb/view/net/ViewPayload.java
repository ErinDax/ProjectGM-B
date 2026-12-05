package cn.erindax.projectgmb.view.net;

import cn.erindax.projectgmb.ProjectGmB;
import cn.erindax.projectgmb.network.codec.ByteBufCodecs;
import cn.erindax.projectgmb.network.codec.CustomPacketPayload;
import cn.erindax.projectgmb.network.codec.StreamCodec;
import net.minecraft.network.FriendlyByteBuf;

public record ViewPayload(int mode, boolean locked) implements CustomPacketPayload {

	public static final int KEEP = -1;

	public static final CustomPacketPayload.Type<ViewPayload> TYPE =
		new CustomPacketPayload.Type<>(ProjectGmB.id("view"));

	public static final StreamCodec<FriendlyByteBuf, ViewPayload> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.VAR_INT, ViewPayload::mode,
		ByteBufCodecs.BOOL, ViewPayload::locked,
		ViewPayload::new);

	public static ViewPayload unlock() {
		return new ViewPayload(KEEP, false);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
