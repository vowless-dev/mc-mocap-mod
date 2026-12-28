package net.vowless.mocapfigura;

import net.minecraft.server.level.ServerPlayer;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;

/** Ping of an avatar, a function call with arguments that its script sends to other players. */
public class PingAction implements MocapAction
{
	private final int id;
	private final byte[] data;

	public PingAction(int id, byte[] data)
	{
		this.id = id;
		this.data = data;
	}

	public PingAction(Reader reader)
	{
		id = reader.readInt();
		data = new byte[reader.readPackedInt()];
		for (int i = 0; i < data.length; i++) { data[i] = reader.readByte(); }
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addInt(id);
		writer.addPackedInt(data.length);
		for (byte b : data) { writer.addByte(b); }
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		return ctx.getEntity() instanceof ServerPlayer actor && MocapFigura.ping(actor, id, data) ? Result.OK : Result.IGNORED;
	}
}
