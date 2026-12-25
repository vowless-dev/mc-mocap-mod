package net.mt1006.mocap.voice;

import net.mt1006.mocap.mocap.settings.Settings;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** Collects voice of a single player, as it's received on a different thread than the one used for recording. */
public class VoiceRecorder
{
	private static final int MAX_WAITING_FRAMES = 100;
	private static final List<VoiceRecorder> ACTIVE = new CopyOnWriteArrayList<>();

	private final UUID player;
	private final ConcurrentLinkedQueue<VoiceFrame> frames = new ConcurrentLinkedQueue<>();

	public VoiceRecorder(UUID player)
	{
		this.player = player;
	}

	public static void onVoice(UUID player, VoiceFrame frame)
	{
		if (!Settings.RECORD_VOICE.val) { return; }

		for (VoiceRecorder recorder : ACTIVE)
		{
			if (recorder.player.equals(player) && recorder.frames.size() < MAX_WAITING_FRAMES) { recorder.frames.add(frame); }
		}
	}

	public void setActive(boolean active)
	{
		if (!active) { ACTIVE.remove(this); }
		else if (!ACTIVE.contains(this)) { ACTIVE.add(this); }
	}

	public static void deactivateAll()
	{
		ACTIVE.clear();
	}

	public void collect(Consumer<VoiceFrame> consumer)
	{
		VoiceFrame frame;
		while ((frame = frames.poll()) != null) { consumer.accept(frame); }
	}

	public void clear()
	{
		frames.clear();
	}
}
