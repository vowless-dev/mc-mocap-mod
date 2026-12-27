package net.mt1006.mocap.voice;

import net.minecraft.world.entity.Entity;
import net.mt1006.mocap.utils.Utils;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Plays recorded voice of a single actor. Frames are added once per tick, multiple at a time,
 * so to keep the sound smooth they are sent from a separate thread, in the same pace as they were recorded.
 */
public class VoicePlayer
{
	private static final long START_DELAY_NANOS = 3 * VoiceFrame.DURATION_NANOS;
	private static final int MAX_WAITING_FRAMES = 150;

	/** Used to not play everything at once when part of a recording is being skipped. Only used on the server thread. */
	public static boolean skipping = false;

	private static final List<VoicePlayer> ACTIVE = new CopyOnWriteArrayList<>();
	private static @Nullable ScheduledExecutorService executor = null;

	private final ConcurrentLinkedQueue<VoiceFrame> frames = new ConcurrentLinkedQueue<>();
	private volatile @Nullable VoiceChat.Channel channel = null;
	private volatile boolean finishing = false;
	private boolean playing = false;
	private long nextFrameTime = 0;

	public void add(Entity entity, VoiceFrame frame)
	{
		if (skipping) { return; }

		if (channel == null)
		{
			channel = VoiceChat.createChannel(entity);
			if (channel == null) { return; }
			activate(this);
		}

		// it's too far behind, e.g. because of lags
		if (frames.size() >= MAX_WAITING_FRAMES) { frames.clear(); }
		frames.add(frame);
		VoiceInteraction.onVoice(entity, channel, frame);
	}

	/** After lags the voice may be behind the playback, so it isn't cut off. The actor disappears, so the rest is played from its position. */
	public void finish(Entity entity)
	{
		VoiceChat.Channel oldChannel = channel;
		VoiceChat.Channel newChannel = (oldChannel != null && !frames.isEmpty()) ? VoiceChat.createLocationalChannel(entity) : null;
		if (newChannel == null) { close(); return; }

		finishing = true;
		channel = newChannel;
		oldChannel.flush();
		oldChannel.close();
	}

	public void close()
	{
		frames.clear();
		if (channel == null) { return; }
		deactivate(this);
		channel.flush();
		channel.close();
		channel = null;
	}

	private void sendFrames(VoiceChat.Channel channel, long time)
	{
		if (!playing)
		{
			if (frames.isEmpty()) { return; }
			playing = true;
			nextFrameTime = time + START_DELAY_NANOS;
		}

		while (time - nextFrameTime >= 0)
		{
			VoiceFrame frame = frames.poll();
			if (frame == null || frame.isEnd())
			{
				playing = false;
				if (frame != null) { channel.flush(); }
				if (finishing && frames.isEmpty()) { close(); }
				return;
			}

			channel.send(frame);
			nextFrameTime += VoiceFrame.DURATION_NANOS;
		}
	}

	private static synchronized void activate(VoicePlayer player)
	{
		ACTIVE.add(player);
		if (executor != null) { return; }

		executor = Executors.newSingleThreadScheduledExecutor((runnable) ->
		{
			Thread thread = new Thread(runnable, "Mocap voice");
			thread.setDaemon(true);
			return thread;
		});
		executor.scheduleAtFixedRate(VoicePlayer::sendAll, 0, VoiceFrame.DURATION_NANOS / 2, TimeUnit.NANOSECONDS);
	}

	private static synchronized void deactivate(VoicePlayer player)
	{
		ACTIVE.remove(player);
		if (!ACTIVE.isEmpty() || executor == null) { return; }

		executor.shutdown();
		executor = null;
	}

	private static void sendAll()
	{
		long time = System.nanoTime();
		for (VoicePlayer player : ACTIVE)
		{
			VoiceChat.Channel channel = player.channel;
			if (channel == null) { continue; }

			try { player.sendFrames(channel, time); }
			catch (Exception e)
			{
				ACTIVE.remove(player);
				Utils.exception(e, "Exception occurred while playing voice!");
			}
		}
	}
}
