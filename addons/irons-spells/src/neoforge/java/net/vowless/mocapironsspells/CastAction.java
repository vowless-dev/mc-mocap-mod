package net.vowless.mocapironsspells;

import net.minecraft.server.level.ServerPlayer;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;

/** Start of a spell. Iron's Spells does the rest for the actor. */
public class CastAction implements MocapAction
{
	private final String spell;
	private final int level;

	public CastAction(String spell, int level)
	{
		this.spell = spell;
		this.level = level;
	}

	public CastAction(Reader reader)
	{
		spell = reader.readString();
		level = reader.readPackedInt();
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addString(spell);
		writer.addPackedInt(level);
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (!(ctx.getEntity() instanceof ServerPlayer actor)) { return Result.IGNORED; }
		SpellPlayback.add(actor, ctx, () -> SpellPlayback.cast(actor, spell, level));
		return Result.OK;
	}
}
