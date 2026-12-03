package cn.erindax.projectgmb.client.music;

import net.minecraft.client.sounds.AudioStream;
import org.lwjgl.BufferUtils;

import javax.sound.sampled.AudioFormat;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public final class MonoAudioStream implements AudioStream {

	private static final int SAMPLE_BYTES = 2;

	private final AudioStream inner;
	private final AudioFormat format;
	private final int channels;

	private MonoAudioStream(AudioStream inner, AudioFormat source) {
		this.inner = inner;
		this.channels = source.getChannels();
		this.format = new AudioFormat(source.getSampleRate(), 16, 1, true, source.isBigEndian());
	}

	public static AudioStream of(AudioStream stream) {
		AudioFormat format = stream.getFormat();
		if (format.getChannels() <= 1 || format.getSampleSizeInBits() != 16) {
			return stream;
		}
		return new MonoAudioStream(stream, format);
	}

	@Override
	public AudioFormat getFormat() {
		return format;
	}

	@Override
	public ByteBuffer read(int size) throws IOException {
		ByteBuffer source = inner.read(size * channels);
		if (source == null) {
			return null;
		}
		source.order(ByteOrder.nativeOrder());
		int frames = source.remaining() / (SAMPLE_BYTES * channels);
		ByteBuffer out = BufferUtils.createByteBuffer(frames * SAMPLE_BYTES);
		for (int i = 0; i < frames; i++) {
			int sum = 0;
			for (int c = 0; c < channels; c++) {
				sum += source.getShort();
			}
			out.putShort((short) (sum / channels));
		}
		out.flip();
		return out;
	}

	@Override
	public void close() throws IOException {
		inner.close();
	}
}
