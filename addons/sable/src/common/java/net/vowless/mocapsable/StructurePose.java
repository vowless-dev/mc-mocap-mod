package net.vowless.mocapsable;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaterniond;
import org.joml.Vector3d;

import java.util.UUID;

/** Position and rotation of the structure that the recorded player is on. */
public class StructurePose implements MocapStateAction
{
	private static final double PRECISION = 0.0005;
	private final @Nullable UUID structure;
	private final Vector3d pos;
	private final Quaterniond rotation;

	private StructurePose(@Nullable UUID structure, Vector3d pos, Quaterniond rotation)
	{
		this.structure = structure;
		this.pos = pos;
		this.rotation = rotation;
	}

	public StructurePose(Reader reader)
	{
		structure = reader.readBoolean() ? new UUID(reader.readLong(), reader.readLong()) : null;
		pos = structure != null ? new Vector3d(reader.readDouble(), reader.readDouble(), reader.readDouble()) : new Vector3d();
		rotation = structure != null ? new Quaterniond(reader.readDouble(), reader.readDouble(), reader.readDouble(), reader.readDouble()) : new Quaterniond();
	}

	public static @Nullable StructurePose fromEntity(Entity entity)
	{
		if (!(entity instanceof ServerPlayer)) { return null; }
		SubLevel subLevel = Sable.HELPER.getTrackingOrVehicleSubLevel(entity);
		if (subLevel == null) { return new StructurePose(null, new Vector3d(), new Quaterniond()); }

		Pose3dc pose = subLevel.logicalPose();
		return new StructurePose(subLevel.getUniqueId(), new Vector3d(pose.position()), new Quaterniond(pose.orientation()));
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		StructurePose previous = (StructurePose)previousAction;
		return !java.util.Objects.equals(structure, previous.structure) || pos.distanceSquared(previous.pos) > PRECISION * PRECISION
				|| Math.abs(rotation.dot(previous.rotation)) < 1.0 - PRECISION * PRECISION;
	}

	@Override public boolean shouldBeInitialized()
	{
		return structure != null;
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addBoolean(structure != null);
		if (structure == null) { return; }
		writer.addLong(structure.getMostSignificantBits());
		writer.addLong(structure.getLeastSignificantBits());
		for (double val : new double[] {pos.x, pos.y, pos.z, rotation.x, rotation.y, rotation.z, rotation.w}) { writer.addDouble(val); }
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		Entity entity = ctx.getEntity();
		if (entity == null || StructurePlayback.isMoved(ctx)) { return Result.IGNORED; }

		// after leaving it the structure moves on its own again
		StructurePlayback.setPose(entity, structure != null ? this : null, ctx);
		return Result.OK;
	}

	void apply(Entity entity)
	{
		if (!(StructurePlayback.getStructure(entity.level(), structure) instanceof ServerSubLevel subLevel)) { return; }
		RigidBodyHandle handle = RigidBodyHandle.of(subLevel);
		if (handle == null || !handle.isValid()) { return; }

		handle.teleport(pos, rotation);
		// gravity and engines would move it before the next tick
		handle.addLinearAndAngularVelocity(handle.getLinearVelocity(new Vector3d()).negate(), handle.getAngularVelocity(new Vector3d()).negate());
	}
}
