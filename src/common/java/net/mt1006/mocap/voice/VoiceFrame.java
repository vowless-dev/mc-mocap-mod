package net.mt1006.mocap.voice;

/** 20 milliseconds of encoded sound. Empty data means that the player stopped talking. */
public record VoiceFrame(byte[] data, boolean whispering)
{
	public static final long DURATION_NANOS = 20_000_000L;

	public boolean isEnd()
	{
		return data.length == 0;
	}
}
