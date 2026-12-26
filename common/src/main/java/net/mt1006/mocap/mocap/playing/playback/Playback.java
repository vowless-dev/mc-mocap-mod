package net.mt1006.mocap.mocap.playing.playback;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.mt1006.mocap.api.v1.controller.config.MocapPlaybackConfig;
import net.mt1006.mocap.api.v1.modifiers.MocapModifiers;
import net.mt1006.mocap.api.v1.modifiers.MocapTimeModifiers;
import net.mt1006.mocap.command.CommandsContext;
import net.mt1006.mocap.mocap.recording.RecordingContext;
import net.mt1006.mocap.mocap.recording.RecordingManager;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public abstract class Playback
{
	//TODO: "playback.start.error.loop" and "playback.start.error.load" as failures, not errors

	protected final boolean isRoot;
	public final @Nullable ServerPlayer owner;
	public final MocapPlaybackConfig config;
	protected boolean finished = false, stopped = false;
	protected final MocapModifiers modifiers;
	protected int tickCounter = 0; //TODO: StartContext?
	protected int waitOnEnd = 0;
	private double speedProgress = 0.0;

	protected Playback(boolean isRoot, @Nullable ServerPlayer owner, MocapPlaybackConfig config, MocapModifiers modifiers)
	{
		this.isRoot = isRoot;
		this.owner = owner;
		this.config = config;
		this.modifiers = modifiers;
	}

	public final void tick()
	{
		double speed = modifiers.getTimeModifiers().getSpeed();
		if (speed == 1.0)
		{
			tickOnce();
			return;
		}

		speedProgress += speed + 1.0e-9; // prevents skipping ticks because of rounding (e.g. for 10 * 0.1)
		while (speedProgress >= 1.0 && !stopped)
		{
			speedProgress -= 1.0;
			tickOnce();
		}
	}

	private void tickOnce()
	{
		if (finished) { return; }

		if (shouldExecuteTick())
		{
			if (waitOnEnd != 0)
			{
				if (waitOnEnd == 1) { finished = true; }
				waitOnEnd--;
			}
			else
			{
				executeTick();
			}
			tickCounter++;
		}

		if (finished && modifiers.getTimeModifiers().getLoop()) { loop(); }
		else if (shouldSelfStop()) { stop(); }
	}

	protected abstract void executeTick();

	/** Puts all actors on their start positions, without playing anything. */
	public abstract void preview();

	/** Adds main entities of all played recordings to the list. */
	public abstract void collectActors(List<Entity> actors);

	public abstract void stop();

	protected abstract void loop();

	protected abstract boolean shouldSelfStop();

	protected boolean isActive()
	{
		if (stopped) { return false; }

		if (isEndless()) { return false; }
		return modifiers.getTimeModifiers().getLoop() || !finished;
	}

	/** Repeats until something else ends, so the parent shouldn't wait for it. */
	protected boolean isEndless()
	{
		MocapTimeModifiers timeModifiers = modifiers.getTimeModifiers();
		return timeModifiers.getLoop() && timeModifiers.getWaitForParentEnd();
	}

	protected boolean shouldExecuteTick()
	{
		if (CommandsContext.haveSyncEnabled == 0 || owner == null) { return true; }

		CommandsContext commandsContext = CommandsContext.get(owner);
		if (!commandsContext.getSync()) { return true; }

		for (RecordingContext ctx : RecordingManager.bySourcePlayer(owner))
		{
			if (ctx.getState() == RecordingContext.State.RECORDING) { return true; }
		}
		return false;
	}

	protected void finishOrWaitOnEnd()
	{
		int timeWaitOnEnd = modifiers.getTimeModifiers().getWaitOnEnd().ticks;
		if (timeWaitOnEnd == 0) { finished = true; }
		else { waitOnEnd = timeWaitOnEnd; }
	}
}
