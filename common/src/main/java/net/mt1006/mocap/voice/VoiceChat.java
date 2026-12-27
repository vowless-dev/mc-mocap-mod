package net.mt1006.mocap.voice;

import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

/** Connects mocap with a voice chat mod. Doesn't use any of its classes, so it can be used when it isn't installed. */
public class VoiceChat
{
	private static volatile @Nullable Backend backend = null;

	public static void setBackend(@Nullable Backend newBackend)
	{
		backend = newBackend;
	}

	/** Returns null if there is no voice chat mod or its server isn't running. */
	public static @Nullable Channel createChannel(Entity entity)
	{
		Backend currentBackend = backend;
		return currentBackend != null ? currentBackend.createChannel(entity) : null;
	}

	/** Voice from the current position of the entity, also after the entity gets removed. */
	public static @Nullable Channel createLocationalChannel(Entity entity)
	{
		Backend currentBackend = backend;
		return currentBackend != null ? currentBackend.createLocationalChannel(entity) : null;
	}

	public interface Backend
	{
		@Nullable Channel createChannel(Entity entity);
		@Nullable Channel createLocationalChannel(Entity entity);
	}

	/** Has to support being used from any thread. */
	public interface Channel
	{
		void send(VoiceFrame frame);
		void flush();

		/** Loudness in decibels, from -127 to 0. */
		double getLoudness(VoiceFrame frame);

		void close();
	}
}
