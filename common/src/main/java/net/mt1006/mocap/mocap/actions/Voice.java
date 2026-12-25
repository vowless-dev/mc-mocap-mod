package net.mt1006.mocap.mocap.actions;

import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.mocap.playing.playback.ActionContext;
import net.mt1006.mocap.mocap.settings.Settings;
import net.mt1006.mocap.voice.VoiceFrame;

public class Voice implements MocapAction
{
	private static final byte FLAG_WHISPERING = 0b01;
	private final VoiceFrame frame;

	public Voice(VoiceFrame frame)
	{
		this.frame = frame;
	}

	public Voice(Reader reader)
	{
		boolean whispering = (reader.readByte() & FLAG_WHISPERING) != 0;
		byte[] data = new byte[reader.readPackedInt()];
		for (int i = 0; i < data.length; i++) { data[i] = reader.readByte(); }
		frame = new VoiceFrame(data, whispering);
	}

	@Override public void write(Writer writer, MocapRecordingData data)
	{
		writer.addByte(frame.whispering() ? FLAG_WHISPERING : 0);
		writer.addPackedInt(frame.data().length);
		for (byte b : frame.data()) { writer.addByte(b); }
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		// voice can't be played with a different speed than the recorded one
		boolean normalSpeed = ctx.getModifiers().getTimeModifiers().getSpeed() == 1.0 && Settings.PLAYBACK_SPEED.val == 1.0;
		if (!Settings.PLAY_VOICE.val || !normalSpeed || !(ctx instanceof ActionContext actionContext)) { return Result.IGNORED; }

		actionContext.voicePlayer.add(ctx.getMainEntity(), frame);
		return Result.OK;
	}
}
