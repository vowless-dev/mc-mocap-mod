package net.vowless.mocapsable;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.mixinterface.entity.entity_sublevel_collision.EntityMovementExtension;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** Position on the structure the entity stands on. Without a structure the ID is null and mocap moves it as usual. */
public class StructurePosition implements MocapStateAction
{
	private static final double PRECISION = 0.0001;
	private final @Nullable UUID structure;
	private final Vec3 pos;

	private StructurePosition(@Nullable UUID structure, Vec3 pos)
	{
		this.structure = structure;
		this.pos = pos;
	}

	public StructurePosition(Reader reader)
	{
		structure = reader.readBoolean() ? new UUID(reader.readLong(), reader.readLong()) : null;
		pos = structure != null ? new Vec3(reader.readDouble(), reader.readDouble(), reader.readDouble()) : Vec3.ZERO;
	}

	public static StructurePosition fromEntity(Entity entity)
	{
		SubLevel subLevel = Sable.HELPER.getTrackingSubLevel(entity);
		return subLevel != null
				? new StructurePosition(subLevel.getUniqueId(), subLevel.logicalPose().transformPositionInverse(entity.position()))
				: new StructurePosition(null, Vec3.ZERO);
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		StructurePosition previous = (StructurePosition)previousAction;
		return !java.util.Objects.equals(structure, previous.structure) || pos.distanceToSqr(previous.pos) > PRECISION * PRECISION;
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
		writer.addDouble(pos.x);
		writer.addDouble(pos.y);
		writer.addDouble(pos.z);
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		Entity entity = ctx.getEntity();
		if (entity == null || StructurePlayback.isMoved(ctx)) { return Result.IGNORED; }

		StructurePlayback.setPosition(entity, structure != null ? this : null);
		if (structure == null) { ((EntityMovementExtension)entity).sable$setTrackingSubLevel(null); }
		return Result.OK;
	}

	/** Does nothing if the structure doesn't exist anymore, so the entity stays where it was recorded. */
	void apply(Entity entity)
	{
		SubLevel subLevel = StructurePlayback.getStructure(entity.level(), structure);
		if (subLevel == null) { return; }

		entity.setPos(subLevel.logicalPose().transformPosition(pos));
		((EntityMovementExtension)entity).sable$setTrackingSubLevel(subLevel); // it's sent to clients relatively to the structure
	}
}
