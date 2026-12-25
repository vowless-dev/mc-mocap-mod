package net.mt1006.mocap.mocap.playing.playback;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.mt1006.mocap.api.v1.controller.MocapPlaybackRoot;
import net.mt1006.mocap.api.v1.controller.config.MocapPlaybackConfig;
import net.mt1006.mocap.voice.VoicePlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PlaybackRoot implements MocapPlaybackRoot
{
	private final Playback instance;
	private final String id;
	private final String name;
	private final String suggestedId;
	private final MocapPlaybackConfig config;
	private final boolean isHidden;
	private boolean isPaused = false;

	public PlaybackRoot(Playback instance, int id, String name, MocapPlaybackConfig config, boolean isHidden)
	{
		this.instance = instance;
		this.id = String.valueOf(id);
		this.name = name;
		this.suggestedId = String.format(Locale.ROOT, "%03d-%s", id, name);
		this.config = config;
		this.isHidden = isHidden;
	}

	@Override public String getId()
	{
		return id;
	}

	@Override public String getSuggestedId()
	{
		return suggestedId;
	}

	@Override public String getRootName()
	{
		return name;
	}

	@Override public @Nullable ServerPlayer getOwner()
	{
		return instance.owner;
	}

	@Override public MocapPlaybackConfig getConfig()
	{
		return config;
	}

	@Override public boolean isHidden()
	{
		return isHidden;
	}

	@Override public boolean isFinished()
	{
		return instance.finished;
	}

	@Override public void stop()
	{
		if (!instance.finished) { instance.stop(); }
	}

	public void tick()
	{
		instance.tick();
	}

	public boolean isPaused() {
		return isPaused;
	}

	public boolean togglePause() {
		isPaused = !isPaused;
		return isPaused;
	}

	/** Actors stay on their start positions until playback is resumed or stopped. */
	public void preview()
	{
		instance.preview();
		isPaused = true;
	}

	public List<Entity> getActors()
	{
		List<Entity> actors = new ArrayList<>();
		instance.collectActors(actors);
		return actors;
	}

	public int getCurrentTick() {
		return instance.tickCounter;
	}

	public void fastForwardTo(int targetTick) {
		VoicePlayer.skipping = true;
		try {
			for (int i = 0; i < targetTick; i++) {
				tick();
			}
		}
		finally { VoicePlayer.skipping = false; }
	}
}
