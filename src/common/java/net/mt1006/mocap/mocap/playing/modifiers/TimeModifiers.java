package net.mt1006.mocap.mocap.playing.modifiers;

import net.mt1006.mocap.api.v1.io.CommandOutput;
import net.mt1006.mocap.api.v1.modifiers.MocapTime;
import net.mt1006.mocap.api.v1.modifiers.MocapTimeModifiers;
import net.mt1006.mocap.command.io.FullCommandInfo;
import net.mt1006.mocap.mocap.files.SceneFiles;
import org.jetbrains.annotations.Nullable;

public class TimeModifiers implements MocapTimeModifiers
{
	public static final TimeModifiers DEFAULT =
			new TimeModifiers(MocapTime.ZERO, MocapTime.ZERO, MocapTime.ZERO, true, false, 1.0);
	private final MocapTime startDelay;
	private final MocapTime waitOnStart;
	private final MocapTime waitOnEnd;
	private final boolean waitForParentEnd;
	private final boolean loop;
	private final double speed;

	private TimeModifiers(MocapTime startDelay, MocapTime waitOnStart, MocapTime waitOnEnd, boolean waitForParentEnd, boolean loop, double speed)
	{
		this.startDelay = startDelay;
		this.waitOnStart = waitOnStart;
		this.waitOnEnd = waitOnEnd;
		this.waitForParentEnd = waitForParentEnd;
		this.loop = loop;
		this.speed = speed;
	}

	private TimeModifiers(SceneFiles.Reader reader)
	{
		this.startDelay = MocapTime.fromSeconds(reader.readDouble("start_delay", 0.0));
		this.waitOnStart = MocapTime.fromSeconds(reader.readDouble("wait_on_start", 0.0));
		this.waitOnEnd = MocapTime.fromSeconds(reader.readDouble("wait_on_end", 0.0));
		this.waitForParentEnd = reader.readBoolean("wait_for_parent_end", true);
		this.loop = reader.readBoolean("loop", false);
		this.speed = reader.readDouble("speed", 1.0);
	}

	public static TimeModifiers fromObject(@Nullable SceneFiles.Reader reader)
	{
		return reader != null ? new TimeModifiers(reader) : DEFAULT;
	}

	public static MocapTimeModifiers fromLegacyScene(double waitOnStart)
	{
		return DEFAULT.withWaitOnStart(MocapTime.fromSeconds(waitOnStart));
	}

	@Override public MocapTime getStartDelay()
	{
		return startDelay;
	}

	@Override public MocapTimeModifiers withStartDelay(MocapTime val)
	{
		return new TimeModifiers(val, waitOnStart, waitOnEnd, waitForParentEnd, loop, speed);
	}

	@Override public MocapTime getWaitOnStart()
	{
		return waitOnStart;
	}

	@Override public MocapTimeModifiers withWaitOnStart(MocapTime val)
	{
		return new TimeModifiers(startDelay, val, waitOnEnd, waitForParentEnd, loop, speed);
	}

	@Override public MocapTime getWaitOnEnd()
	{
		return waitOnEnd;
	}

	@Override public MocapTimeModifiers withWaitOnEnd(MocapTime val)
	{
		return new TimeModifiers(startDelay, waitOnStart, val, waitForParentEnd, loop, speed);
	}

	@Override public boolean getWaitForParentEnd()
	{
		return waitForParentEnd;
	}

	@Override public MocapTimeModifiers withWaitForParentEnd(boolean val)
	{
		return new TimeModifiers(startDelay, waitOnStart, waitOnEnd, val, loop, speed);
	}

	@Override public boolean getLoop()
	{
		return loop;
	}

	@Override public MocapTimeModifiers withLoop(boolean val)
	{
		return new TimeModifiers(startDelay, waitOnStart, waitOnEnd, waitForParentEnd, val, speed);
	}

	@Override public double getSpeed()
	{
		return speed;
	}

	@Override public MocapTimeModifiers withSpeed(double val)
	{
		return new TimeModifiers(startDelay, waitOnStart, waitOnEnd, waitForParentEnd, loop, val);
	}

	@Override public int getWaitTicksSum()
	{
		return startDelay.ticks + waitOnStart.ticks;
	}

	@Override public boolean areDefault()
	{
		return startDelay.ticks == 0 && waitOnStart.ticks == 0
				&& waitOnEnd.ticks == 0 && waitForParentEnd && !loop && speed == 1.0;
	}

	@Override public MocapTimeModifiers mergeWithParent(MocapTimeModifiers parent)
	{
		return new TimeModifiers(startDelay.add(parent.getStartDelay()),
				waitOnStart.add(parent.getWaitOnStart()),
				waitOnEnd,
				waitForParentEnd,
				loop,
				speed);
	}

	@Override public @Nullable SceneFiles.Writer save()
	{
		if (areDefault()) { return null; }

		SceneFiles.Writer writer = new SceneFiles.Writer();
		writer.addDouble("start_delay", startDelay.seconds, 0.0);
		writer.addDouble("wait_on_start", waitOnStart.seconds, 0.0);
		writer.addDouble("wait_on_end", waitOnEnd.seconds, 0.0);
		writer.addBoolean("wait_for_parent_end", waitForParentEnd, true);
		writer.addBoolean("loop", loop, false);
		writer.addDouble("speed", speed, 1.0);

		return writer;
	}

	@Override public void list(CommandOutput out)
	{
		out.sendSuccess("scenes.element_info.time.start_delay", startDelay.seconds, startDelay.ticks);
		out.sendSuccess("scenes.element_info.time.wait_on_start", waitOnStart.seconds, waitOnStart.ticks);
		out.sendSuccess("scenes.element_info.time.wait_on_end", waitOnEnd.seconds, waitOnEnd.ticks);
		out.sendSuccess("scenes.element_info.time.wait_for_parent_end." + waitForParentEnd);
		out.sendSuccess("scenes.element_info.time.loop." + loop);
		out.sendSuccess("scenes.element_info.time.speed", speed);
	}

	@Override public @Nullable MocapTimeModifiers modify(FullCommandInfo info, int propertyNodePos)
	{
		//? if >=1.20.6 {
		switch (info.getNode(propertyNodePos))
		//?} elif <1.20.6 {
		/*String modifierName = info.getNode(propertyNodePos);
		if (modifierName == null) { return null; }
		switch (modifierName)
		*///?}
		{
			case "start_delay":
				return withStartDelay(MocapTime.fromSeconds(info.getDouble("seconds")));

			case "wait_on_start":
				return withWaitOnStart(MocapTime.fromSeconds(info.getDouble("seconds")));

			case "wait_on_end":
				return withWaitOnEnd(MocapTime.fromSeconds(info.getDouble("seconds")));

			case "wait_for_parent_end":
				return withWaitForParentEnd(info.getBool("wait_for_parent_end"));

			case "loop":
				return withLoop(info.getBool("loop"));

			case "speed":
				return withSpeed(info.getDouble("speed"));

			//? if >=1.20.6 {
			case null, default:
			//?} elif <1.20.6 {
			/*default:
			*///?}
				return null;
		}
	}
}
