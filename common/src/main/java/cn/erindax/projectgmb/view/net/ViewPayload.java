package cn.erindax.projectgmb.view.net;

import cn.erindax.projectgmb.ProjectGmB;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ViewPayload(int mode, boolean locked) implements CustomPacketPayload {

	public static final int KEEP = -1;

	public static final CustomPacketPayload.Type<ViewPayload> TYPE =
		new CustomPacketPayload.Type<>(ProjectGmB.id("view"));

	public static final StreamCodec<RegistryFriendlyByteBuf, ViewPayload> STREAM_CODEC = StreamCodec.composite(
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
