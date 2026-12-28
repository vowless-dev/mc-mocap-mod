package net.vowless.mocapwoodwalkers;

import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.minecraft.world.entity.player.Player;

/** Entity event that starts an animation of the mob, e.g. the sonic boom of a warden. */
public class MorphEvent implements MocapAction
{
	private final byte event;

	public MorphEvent(byte event) { this.event = event; }
	public MorphEvent(Reader reader) { event = reader.readByte(); }

	@Override public void write(Writer writer, MocapRecordingData data)
	{
		writer.addByte(event);
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (!(ctx.getEntity() instanceof Player actor)) { return Result.IGNORED; }
		ctx.getLevel().broadcastEntityEvent(actor, event);
		return Result.OK;
	}
}
