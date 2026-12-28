package net.vowless.mocapvs;

import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.mt1006.mocap.api.v1.extension.MocapSetting;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import org.jetbrains.annotations.Nullable;
import org.valkyrienskies.core.api.ships.ServerShip;
import org.valkyrienskies.mod.common.VSGameUtilsKt;

import java.util.HashMap;
import java.util.Map;

/** Ships move every tick, also when nothing changes in the recording, so actors have to be moved with them. */
public class ShipPlayback
{
	/** Without it only actors are moved. */
	static MocapSetting<Boolean> replayShips;
	private static final Map<Entity, PlayedPose> poses = new HashMap<>();
	private static final Map<Entity, ShipPosition> positions = new HashMap<>();

	static void setPose(Entity entity, @Nullable ShipPose pose, MocapActionContext ctx)
	{
		if (pose != null) { poses.put(entity, new PlayedPose(pose, ctx)); }
		else { poses.remove(entity); }
	}

	static void setPosition(Entity entity, @Nullable ShipPosition position)
	{
		if (position != null) { positions.put(entity, position); }
		else { positions.remove(entity); }
	}

	/** Has to be called after mocap moved its actors. */
	public static void onEndTick()
	{
		poses.keySet().removeIf(Entity::isRemoved);
		positions.keySet().removeIf(Entity::isRemoved);
		poses.forEach((entity, played) -> { if (replayShips.get(played.ctx)) { played.pose.apply(entity); } });
		positions.forEach((entity, position) -> position.apply(entity));
	}

	public static void onServerStop()
	{
		poses.clear();
		positions.clear();
	}

	static @Nullable ServerShip getShip(Level level, long id)
	{
		if (id == ShipPosition.NO_SHIP || !(level instanceof ServerLevel serverLevel)) { return null; }
		return VSGameUtilsKt.getShipObjectWorld(serverLevel).getAllShips().getById(id);
	}

	/** The setting can be different for each recording, so its context is needed. */
	private record PlayedPose(ShipPose pose, MocapActionContext ctx) {}

	/** With an offset, rotation or scale the playback is somewhere else than the ship. */
	static boolean isMoved(MocapActionContext ctx)
	{
		Vec3 pos = new Vec3(1.0, 2.0, 3.0);
		return ctx.getTransformer().transformPos(pos).distanceToSqr(pos) > 0.000001;
	}
}
