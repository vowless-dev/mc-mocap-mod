package net.vowless.mocapironsspells;

import io.redspace.ironsspellbooks.api.magic.MagicData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import org.jetbrains.annotations.Nullable;

/** Only used to notice that the player stopped casting too early. */
public class CastingState implements MocapStateAction
{
	private final boolean casting;

	private CastingState(boolean casting)
	{
		this.casting = casting;
	}

	public CastingState(Reader reader)
	{
		casting = reader.readBoolean();
	}

	public static @Nullable CastingState fromEntity(Entity entity)
	{
		return entity instanceof ServerPlayer player ? new CastingState(MagicData.getPlayerMagicData(player).isCasting()) : null;
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		return casting != ((CastingState)previousAction).casting;
	}

	@Override public boolean shouldBeInitialized()
	{
		return true;
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addBoolean(casting);
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (!(ctx.getEntity() instanceof ServerPlayer actor)) { return Result.IGNORED; }
		SpellPlayback.add(actor, ctx, () -> { if (!casting) { SpellPlayback.stopCasting(actor); } });
		return Result.OK;
	}
}
