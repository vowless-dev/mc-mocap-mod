package net.vowless.mocapdoabarrelroll;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import nl.enjarai.doabarrelroll.api.RollEntity;
import org.jetbrains.annotations.Nullable;

/** Whether a player is rolling with the elytra and how far. Do a Barrel Roll sends it to the players around by itself. */
public class RollState implements MocapStateAction
{
	private final boolean rolling;
	private final float roll;

	private RollState(boolean rolling, float roll)
	{
		this.rolling = rolling;
		this.roll = roll;
	}

	public static RollState read(Reader reader, MocapRecordingData data)
	{
		return new RollState(reader.readBoolean(), reader.readFloat());
	}

	public static @Nullable RollState fromEntity(Entity entity)
	{
		if (!(entity instanceof Player) || !(entity instanceof RollEntity rollEntity)) { return null; }
		boolean rolling = rollEntity.doABarrelRoll$isRolling();
		return new RollState(rolling, rolling ? rollEntity.doABarrelRoll$getRoll() : 0.0f);
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		RollState previous = (RollState)previousAction;
		return rolling != previous.rolling || roll != previous.roll;
	}

	@Override public boolean shouldBeInitialized()
	{
		return rolling;
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addBoolean(rolling);
		writer.addFloat(roll);
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (!(ctx.getEntity() instanceof RollEntity rollEntity)) { return Result.IGNORED; }
		rollEntity.doABarrelRoll$setRolling(rolling);
		rollEntity.doABarrelRoll$setRoll(roll);
		return Result.OK;
	}
}
