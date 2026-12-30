package net.vowless.mocapessential;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import org.jetbrains.annotations.Nullable;

/** What the recorded player wears at this moment, as written by the client part (see EssentialOutfits). */
public class Outfit implements MocapStateAction
{
	private final String outfit;

	private Outfit(String outfit)
	{
		this.outfit = outfit;
	}

	public Outfit(Reader reader)
	{
		outfit = reader.readString();
	}

	public static @Nullable Outfit fromEntity(Entity entity)
	{
		return entity instanceof ServerPlayer player ? new Outfit(MocapEssential.outfitOf(player)) : null;
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		return !outfit.equals(((Outfit)previousAction).outfit);
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addString(outfit);
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (!(ctx.getEntity() instanceof ServerPlayer actor)) { return Result.IGNORED; }
		boolean show = MocapEssential.showCosmetics == null || MocapEssential.showCosmetics.get(ctx);
		MocapEssential.setOutfit(actor, show ? outfit : "");
		return Result.OK;
	}
}
