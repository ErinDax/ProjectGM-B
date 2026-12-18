package cn.erindax.projectgmb.client.music;

import net.minecraft.client.sounds.AudioStream;

import javax.sound.sampled.AudioFormat;
import java.io.IOException;
import java.nio.ByteBuffer;

final class LoopAudioStream implements AudioStream {

	private final SeekingAudioStream.Opener opener;
	private AudioStream inner;

	LoopAudioStream(SeekingAudioStream.Opener opener, AudioStream inner) {
		this.opener = opener;
		this.inner = inner;
	}

	@Override
	public AudioFormat getFormat() {
		return inner.getFormat();
	}

	@Override
	public ByteBuffer read(int size) throws IOException {
		ByteBuffer buffer = inner.read(size);
		if (buffer != null && buffer.hasRemaining()) {
			return buffer;
		}
		inner.close();
		inner = opener.open();
		return inner.read(size);
	}

	@Override
	public void close() throws IOException {
		inner.close();
	}
}
