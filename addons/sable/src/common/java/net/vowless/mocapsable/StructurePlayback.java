package net.vowless.mocapsable;

import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.mt1006.mocap.api.v1.extension.MocapSetting;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Structures move every tick, also when nothing changes in the recording, so actors have to be moved with them. */
public class StructurePlayback
{
	/** Without it only actors are moved. */
	static MocapSetting<Boolean> replayStructures;
	private static final Map<Entity, PlayedPose> poses = new HashMap<>();
	private static final Map<Entity, StructurePosition> positions = new HashMap<>();

	static void setPose(Entity entity, @Nullable StructurePose pose, MocapActionContext ctx)
	{
		if (pose != null) { poses.put(entity, new PlayedPose(pose, ctx)); }
		else { poses.remove(entity); }
	}

	static void setPosition(Entity entity, @Nullable StructurePosition position)
	{
		if (position != null) { positions.put(entity, position); }
		else { positions.remove(entity); }
	}

	/** Has to be called after mocap moved its actors. */
	public static void onEndTick()
	{
		poses.keySet().removeIf(Entity::isRemoved);
		positions.keySet().removeIf(Entity::isRemoved);
		poses.forEach((entity, played) -> { if (replayStructures.get(played.ctx)) { played.pose.apply(entity); } });
		positions.forEach((entity, position) -> position.apply(entity));
	}

	public static void onServerStop()
	{
		poses.clear();
		positions.clear();
	}

	static @Nullable SubLevel getStructure(Level level, @Nullable UUID id)
	{
		SubLevelContainer container = id != null ? SubLevelContainer.getContainer(level) : null;
		return container != null ? container.getSubLevel(id) : null;
	}

	/** The setting can be different for each recording, so its context is needed. */
	private record PlayedPose(StructurePose pose, MocapActionContext ctx) {}

	/** With an offset, rotation or scale the playback is somewhere else than the structure. */
	static boolean isMoved(MocapActionContext ctx)
	{
		Vec3 pos = new Vec3(1.0, 2.0, 3.0);
		return ctx.getTransformer().transformPos(pos).distanceToSqr(pos) > 0.000001;
	}
}
