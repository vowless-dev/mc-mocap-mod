package net.mt1006.mocap.mocap.actions;

import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.mocap.playing.playback.ActionContext;

/** Means that the next swing was caused by placing or breaking a block, dropping an item, etc., so it can't hit anything. */
public class SwingWithoutHit implements MocapAction
{
	public static final SwingWithoutHit INSTANCE = new SwingWithoutHit();

	private SwingWithoutHit() {}

	@Override public void write(Writer writer, MocapRecordingData data) {}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (ctx instanceof ActionContext actionContext) { actionContext.skipNextHit = true; }
		return Result.OK;
	}
}
