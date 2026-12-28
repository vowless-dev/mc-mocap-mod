package net.vowless.mocaptacz;

import net.minecraft.world.entity.LivingEntity;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;

/** Something done with a gun. Which gun it is and how much ammo it has is already recorded by mocap with the item. */
public class GunAction implements MocapAction
{
	private final Type type;
	private final float rotX, rotY, charge; // only for shots

	public GunAction(Type type, float rotX, float rotY, float charge)
	{
		this.type = type;
		this.rotX = rotX;
		this.rotY = rotY;
		this.charge = charge;
	}

	public GunAction(Reader reader)
	{
		type = Type.values()[reader.readByte()];
		rotX = type == Type.SHOOT ? reader.readFloat() : 0.0f;
		rotY = type == Type.SHOOT ? reader.readFloat() : 0.0f;
		charge = type == Type.SHOOT ? reader.readFloat() : 0.0f;
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addByte((byte)type.ordinal());
		if (type != Type.SHOOT) { return; }
		writer.addFloat(rotX);
		writer.addFloat(rotY);
		writer.addFloat(charge);
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (!(ctx.getEntity() instanceof LivingEntity actor)) { return Result.IGNORED; }

		float finRotY = ctx.getTransformer().transformRotation(rotY);
		GunPlayback.add(actor, ctx, switch (type)
		{
			case DRAW -> () -> GunPlayback.draw(actor);
			case SHOOT -> () -> GunPlayback.shoot(actor, rotX, finRotY, charge);
			case RELOAD -> () -> GunPlayback.reload(actor);
			case MELEE -> () -> GunPlayback.melee(actor);
		});
		return Result.OK;
	}

	public enum Type { DRAW, SHOOT, RELOAD, MELEE }
}
