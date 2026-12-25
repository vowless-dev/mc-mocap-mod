package net.mt1006.mocap.mocap.actions.deprecated;

import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.mocap.actions.ActorMessage;
import net.mt1006.mocap.mocap.actions.Die;
import net.mt1006.mocap.mocap.actions.Leave;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Actions used by recording format version 6, which couldn't be read by the original mod. They are converted when loading. */
public abstract class ForkAction implements MocapAction
{
	public abstract List<MocapAction> convert();

	@Override public void write(Writer writer, MocapRecordingData data)
	{
		throw new UnsupportedOperationException("Trying to write read-only action!");
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		return Result.IGNORED;
	}

	private static List<MocapAction> withMessage(@Nullable String message, MocapAction action)
	{
		return message != null ? List.of(ActorMessage.fromJson(message), action) : List.of(action);
	}

	private static @Nullable String readMessage(Reader reader)
	{
		return reader.readBoolean() ? reader.readString() : null;
	}

	public static class DieWithMessage extends ForkAction
	{
		private final @Nullable String message;

		public DieWithMessage(Reader reader)
		{
			message = readMessage(reader);
		}

		@Override public List<MocapAction> convert()
		{
			return withMessage(message, Die.INSTANCE);
		}
	}

	public static class LeaveWithMessage extends ForkAction
	{
		private final @Nullable String message;

		public LeaveWithMessage(Reader reader)
		{
			message = readMessage(reader);
		}

		@Override public List<MocapAction> convert()
		{
			return withMessage(message, Leave.INSTANCE);
		}
	}

	public static class ScoreboardScore extends ForkAction
	{
		public ScoreboardScore(Reader reader)
		{
			reader.readString();
			reader.readInt();
		}

		@Override public List<MocapAction> convert()
		{
			return new ArrayList<>();
		}
	}
}
