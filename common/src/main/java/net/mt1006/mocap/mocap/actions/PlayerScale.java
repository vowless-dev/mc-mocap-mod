package net.mt1006.mocap.mocap.actions;

import net.minecraft.world.entity.Entity;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import org.jetbrains.annotations.Nullable;

/** Size of the recorded player, set with the scale attribute. */
public class PlayerScale implements MocapStateAction
{
	private final double scale;

	private PlayerScale(double scale)
	{
		this.scale = scale;
	}

	public PlayerScale(Reader reader)
	{
		scale = reader.readDouble();
	}

	public static @Nullable PlayerScale fromEntity(Entity entity)
	{
		return null; // there is no scale attribute in this version
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		return scale != ((PlayerScale)previousAction).scale;
	}

	@Override public boolean shouldBeInitialized()
	{
		return scale != 1.0;
	}

	@Override public void write(Writer writer, MocapRecordingData data)
	{
		writer.addDouble(scale);
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		return Result.IGNORED;
	}
}
