package net.vowless.mocapcreate;

//? if >=1.21.11 {
import com.zurrtum.create.content.contraptions.AbstractContraptionEntity;
import com.zurrtum.create.content.contraptions.actors.seat.SeatEntity;
//?} elif <1.21.11 {
/*import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.actors.seat.SeatEntity;
*///?}
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.mt1006.mocap.api.v1.extension.MocapSetting;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Contraptions move every tick, also when nothing changes in the recording, so actors have to be moved with them. */
public class ContraptionPlayback
{
	private static final Map<Entity, ContraptionPosition> positions = new HashMap<>();
	private static final Map<Entity, ContraptionSeat> seats = new HashMap<>();
	private static final Map<Entity, BlockPos> blockSeats = new HashMap<>();
	private static final Set<Entity> sitting = new HashSet<>();
	private static final Map<Entity, PlayedTrain> trains = new HashMap<>();
	/** Without it only actors are moved. */
	static MocapSetting<Boolean> replayTrains;
	/** Actors wait a moment when their contraption starts moving, see MocapCreate. */
	static MocapSetting<Boolean> syncWithContraption;
	private static final int SYNC_TICKS = 2; // players get the start of a contraption about this much later
	private static final Map<Entity, Integer> delays = new HashMap<>();
	private static final Map<Entity, Follow> follows = new HashMap<>();
	private static final Map<Entity, MocapActionContext> contexts = new HashMap<>();

	/** Where an actor was put in the last tick and if its place on the contraption moved then. */
	static class Follow
	{
		@Nullable Vec3 lastTarget, lastPos;
		boolean wasMoving;
		int hold, stillTicks;
	}

	static @Nullable Follow follow(Entity entity)
	{
		int delay = delays.getOrDefault(entity, 0);
		return delay > 0 ? follows.computeIfAbsent(entity, (e) -> new Follow()) : null;
	}

	static int delay(Entity entity)
	{
		return delays.getOrDefault(entity, 0);
	}

	static void setPosition(Entity entity, @Nullable ContraptionPosition position, MocapActionContext ctx)
	{
		if (position != null)
		{
			positions.put(entity, position);
			delays.put(entity, syncWithContraption.get(ctx) ? SYNC_TICKS : 0);
			contexts.put(entity, ctx);
		}
		else { positions.remove(entity); delays.remove(entity); follows.remove(entity); contexts.remove(entity); }
	}

	static void setSeat(Entity entity, @Nullable ContraptionSeat seat)
	{
		if (seat != null) { seats.put(entity, seat); sitting.add(entity); }
		else { seats.remove(entity); }
	}

	static void setBlockSeat(Entity entity, @Nullable BlockPos seat)
	{
		if (seat != null) { blockSeats.put(entity, seat); sitting.add(entity); }
		else { blockSeats.remove(entity); }
	}

	static void setTrain(Entity entity, @Nullable TrainPose pose, MocapActionContext ctx)
	{
		if (pose != null) { trains.put(entity, new PlayedTrain(pose, ctx)); }
		else { trains.remove(entity); }
	}

	/** Has to be called after mocap moved its actors. */
	public static void onEndTick()
	{
		trains.entrySet().removeIf((entry) ->
		{
			boolean enabled = replayTrains.get(entry.getValue().ctx);
			if (entry.getKey().isRemoved())
			{
				if (enabled) { entry.getValue().pose.stop(); }
				return true;
			}
			if (enabled) { entry.getValue().pose.apply(entry.getKey().level()); }
			return false;
		});
		positions.keySet().removeIf(Entity::isRemoved);
		delays.keySet().removeIf(Entity::isRemoved);
		contexts.keySet().removeIf(Entity::isRemoved);
		follows.keySet().removeIf((entity) -> entity.isRemoved() || !positions.containsKey(entity));
		seats.keySet().removeIf(Entity::isRemoved);
		blockSeats.keySet().removeIf(Entity::isRemoved);
		sitting.removeIf((entity) -> entity.isRemoved() || !updateSeat(entity));
		positions.forEach((entity, position) ->
		{
			Vec3 before = entity.position();
			position.apply(entity);
			// mocap already sent where it put the actor, so players have to get the place on the contraption too
			MocapActionContext ctx = contexts.get(entity);
			if (ctx != null && entity.position().distanceToSqr(before) > 1.0e-8) { ctx.fluentMovement(() -> teleportPacket(entity)); }
			//? if >=1.21.11 {
			TrainSync.mark(entity); // so players see actors at their place on the train
			//?}
		});
	}

	/** @return false if the entity got up */
	private static boolean updateSeat(Entity entity)
	{
		ContraptionSeat seat = seats.get(entity);
		BlockPos blockSeat = blockSeats.get(entity);
		if (seat != null) { seat.apply(entity); }
		else if (blockSeat != null) { BlockSeat.apply(entity, blockSeat); }
		else
		{
			if (entity.getVehicle() instanceof SeatEntity || entity.getVehicle() instanceof AbstractContraptionEntity) { entity.stopRiding(); }
			return false;
		}
		return true;
	}

	private static net.minecraft.network.protocol.Packet<?> teleportPacket(Entity entity)
	{
		//? if >=1.21.3 {
		return new net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket(entity.getId(),
				net.minecraft.world.entity.PositionMoveRotation.of(entity), java.util.Set.of(), entity.onGround());
		//?} elif <1.21.3 {
		/*return new net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket(entity);
		*///?}
	}

	public static void onServerStop()
	{
		positions.clear();
		delays.clear();
		contexts.clear();
		follows.clear();
		seats.clear();
		blockSeats.clear();
		sitting.clear();
		trains.clear();
	}

	private record PlayedTrain(TrainPose pose, MocapActionContext ctx) {}

	/** With an offset, rotation or scale the playback is somewhere else than the contraption. */
	static boolean isMoved(MocapActionContext ctx)
	{
		Vec3 pos = new Vec3(1.0, 2.0, 3.0);
		return ctx.getTransformer().transformPos(pos).distanceToSqr(pos) > 0.000001;
	}
}
