package net.vowless.mocapvs;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import org.joml.Vector3d;
import org.valkyrienskies.core.api.ships.ServerShip;
import org.valkyrienskies.mod.common.util.EntityDraggingInformation;
import org.valkyrienskies.mod.common.util.IEntityDraggingInformationProvider;

/** Position on the ship the entity stands on. Without a ship mocap moves it as usual. */
public class ShipPosition implements MocapStateAction
{
	static final long NO_SHIP = -1;
	private static final double PRECISION = 0.0001;
	private final long ship;
	private final Vec3 pos;

	private ShipPosition(long ship, Vec3 pos)
	{
		this.ship = ship;
		this.pos = pos;
	}

	public ShipPosition(Reader reader)
	{
		ship = reader.readBoolean() ? reader.readLong() : NO_SHIP;
		pos = ship != NO_SHIP ? new Vec3(reader.readDouble(), reader.readDouble(), reader.readDouble()) : Vec3.ZERO;
	}

	public static ShipPosition fromEntity(Entity entity)
	{
		ServerShip ship = ShipPlayback.getShip(entity.level(), getShipId(entity));
		if (ship == null) { return new ShipPosition(NO_SHIP, Vec3.ZERO); }
		Vector3d local = ship.getWorldToShip().transformPosition(new Vector3d(entity.getX(), entity.getY(), entity.getZ()));
		return new ShipPosition(ship.getId(), new Vec3(local.x, local.y, local.z));
	}

	/** Also works for a moment after jumping off, in the same way as for Valkyrien Skies. */
	static long getShipId(Entity entity)
	{
		EntityDraggingInformation info = ((IEntityDraggingInformationProvider)entity).getDraggingInformation();
		return info.isEntityBeingDraggedByAShip() && info.getLastShipStoodOn() != null ? info.getLastShipStoodOn() : NO_SHIP;
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		ShipPosition previous = (ShipPosition)previousAction;
		return ship != previous.ship || pos.distanceToSqr(previous.pos) > PRECISION * PRECISION;
	}

	@Override public boolean shouldBeInitialized()
	{
		return ship != NO_SHIP;
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addBoolean(ship != NO_SHIP);
		if (ship == NO_SHIP) { return; }
		writer.addLong(ship);
		writer.addDouble(pos.x);
		writer.addDouble(pos.y);
		writer.addDouble(pos.z);
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		Entity entity = ctx.getEntity();
		if (entity == null || ShipPlayback.isMoved(ctx)) { return Result.IGNORED; }

		ShipPlayback.setPosition(entity, ship != NO_SHIP ? this : null);
		if (ship == NO_SHIP) { ((IEntityDraggingInformationProvider)entity).getDraggingInformation().setLastShipStoodOn(null); }
		return Result.OK;
	}

	/** Does nothing if the ship doesn't exist anymore, so the entity stays where it was recorded. */
	void apply(Entity entity)
	{
		ServerShip serverShip = ShipPlayback.getShip(entity.level(), ship);
		if (serverShip == null) { return; }

		Vector3d world = serverShip.getShipToWorld().transformPosition(new Vector3d(pos.x, pos.y, pos.z));
		entity.setPos(world.x, world.y, world.z);

		EntityDraggingInformation info = ((IEntityDraggingInformationProvider)entity).getDraggingInformation();
		info.setLastShipStoodOn(ship); // it's sent to clients relatively to the ship
		info.setTicksSinceStoodOnShip(0);
	}
}
