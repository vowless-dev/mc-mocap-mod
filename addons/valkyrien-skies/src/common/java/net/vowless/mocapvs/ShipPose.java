package net.vowless.mocapvs;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.valkyrienskies.core.api.ships.ServerShip;
import org.valkyrienskies.mod.common.VSGameUtilsKt;
import org.valkyrienskies.mod.common.ValkyrienSkiesMod;

/** Position and rotation of the ship that the recorded player is on. */
public class ShipPose implements MocapStateAction
{
	private static final double PRECISION = 0.0005;
	private final long ship;
	private final Vector3d pos;
	private final Quaterniond rotation;

	private ShipPose(long ship, Vector3d pos, Quaterniond rotation)
	{
		this.ship = ship;
		this.pos = pos;
		this.rotation = rotation;
	}

	public ShipPose(Reader reader)
	{
		ship = reader.readBoolean() ? reader.readLong() : ShipPosition.NO_SHIP;
		pos = ship != ShipPosition.NO_SHIP ? new Vector3d(reader.readDouble(), reader.readDouble(), reader.readDouble()) : new Vector3d();
		rotation = ship != ShipPosition.NO_SHIP ? new Quaterniond(reader.readDouble(), reader.readDouble(), reader.readDouble(), reader.readDouble()) : new Quaterniond();
	}

	public static @Nullable ShipPose fromEntity(Entity entity)
	{
		if (!(entity instanceof ServerPlayer)) { return null; }
		ServerShip ship = ShipPlayback.getShip(entity.level(), ShipPosition.getShipId(entity));
		if (ship == null && VSGameUtilsKt.getShipMountedTo(entity) != null)
		{
			ship = ShipPlayback.getShip(entity.level(), VSGameUtilsKt.getShipMountedTo(entity).getId()); // for example at the helm
		}
		if (ship == null) { return new ShipPose(ShipPosition.NO_SHIP, new Vector3d(), new Quaterniond()); }
		return new ShipPose(ship.getId(), new Vector3d(ship.getTransform().getPositionInWorld()), new Quaterniond(ship.getTransform().getShipToWorldRotation()));
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		ShipPose previous = (ShipPose)previousAction;
		return ship != previous.ship || pos.distanceSquared(previous.pos) > PRECISION * PRECISION
				|| Math.abs(rotation.dot(previous.rotation)) < 1.0 - PRECISION * PRECISION;
	}

	@Override public boolean shouldBeInitialized()
	{
		return ship != ShipPosition.NO_SHIP;
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addBoolean(ship != ShipPosition.NO_SHIP);
		if (ship == ShipPosition.NO_SHIP) { return; }
		writer.addLong(ship);
		for (double val : new double[] {pos.x, pos.y, pos.z, rotation.x, rotation.y, rotation.z, rotation.w}) { writer.addDouble(val); }
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		Entity entity = ctx.getEntity();
		if (entity == null || ShipPlayback.isMoved(ctx)) { return Result.IGNORED; }

		// after leaving it the ship moves on its own again
		ShipPlayback.setPose(entity, ship != ShipPosition.NO_SHIP ? this : null, ctx);
		return Result.OK;
	}

	void apply(Entity entity)
	{
		ServerShip serverShip = ShipPlayback.getShip(entity.level(), ship);
		if (serverShip == null) { return; }

		// without speed, as gravity and engines would move it before the next tick
		ServerLevel level = (ServerLevel)entity.level();
		var data = ValkyrienSkiesMod.getVsCore().newShipTeleportData(pos, rotation, new Vector3d(), new Vector3d(),
				VSGameUtilsKt.getDimensionId(level), null, null);
		VSGameUtilsKt.getShipObjectWorld(level).teleportShip(serverShip, data);
	}
}
