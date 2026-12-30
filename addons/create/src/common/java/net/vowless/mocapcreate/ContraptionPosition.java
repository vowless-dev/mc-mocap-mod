package net.vowless.mocapcreate;

//? if >=1.21.11 {
import com.zurrtum.create.content.contraptions.AbstractContraptionEntity;
//?} elif <1.21.11 {
/*import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
*///?}
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/** Position on the contraption the entity stands on. Without a contraption mocap moves it as usual. */
public class ContraptionPosition implements MocapStateAction
{
	private static final double PRECISION = 0.0001;
	private static final double JUMP_HEIGHT = 1.5;
	private static final int MAX_LAG_TICKS = 6;
	private static final int MIN_STILL_TICKS = 3;
	private final @Nullable ContraptionId contraption;
	private final Vec3 pos;

	private ContraptionPosition(@Nullable ContraptionId contraption, Vec3 pos)
	{
		this.contraption = contraption;
		this.pos = pos;
	}

	public ContraptionPosition(Reader reader)
	{
		contraption = reader.readBoolean() ? ContraptionId.read(reader) : null;
		pos = contraption != null ? new Vec3(reader.readDouble(), reader.readDouble(), reader.readDouble()) : Vec3.ZERO;
	}

	public static ContraptionPosition fromEntity(Entity entity)
	{
		//? if >=1.21.11 {
		TrainSync.mark(entity);
		// Trains are sent every tick near recordings (TrainSync), so the place the client saw is right. Other contraptions arrive
		// at clients with a delay, and players see actors on them with the same delay, so there the place on the server is used.
		ReportedPosition.Found reported = entity.isPassenger() ? null : ReportedPosition.get(entity);
		if (reported != null && reported.contraption() instanceof com.zurrtum.create.content.trains.entity.CarriageContraptionEntity)
		{
			return new ContraptionPosition(ContraptionId.of(reported.contraption()), reported.local());
		}
		if (reported != null && getContraptionBelow(entity) == null)
		{
			return new ContraptionPosition(ContraptionId.of(reported.contraption()), reported.contraption().toLocalVector(entity.position(), 1.0f));
		}
		//?}
		AbstractContraptionEntity contraption = entity.isPassenger() ? null : getContraptionBelow(entity);
		return contraption != null
				? new ContraptionPosition(ContraptionId.of(contraption), contraption.toLocalVector(entity.position(), 1.0f))
				: new ContraptionPosition(null, Vec3.ZERO);
	}

	/** Create only checks collisions of players on their client, so the server has to look for it. Also works while jumping. */
	static @Nullable AbstractContraptionEntity getContraptionBelow(Entity entity)
	{
		for (AbstractContraptionEntity contraption : entity.level().getEntitiesOfClass(AbstractContraptionEntity.class, entity.getBoundingBox().inflate(4.0)))
		{
			if (contraption.getContraption() == null || !contraption.isAlive()) { continue; }
			for (double y = 0.05; y <= JUMP_HEIGHT; y += 0.25)
			{
				Vec3 below = entity.position().subtract(0.0, y, 0.0);
				if (isStandingOn(entity, contraption, below)) { return contraption; }

				BlockPos blockPos = BlockPos.containing(below);
				if (!entity.level().getBlockState(blockPos).getCollisionShape(entity.level(), blockPos).isEmpty()) { break; } // stands on a normal block
			}
		}
		return null;
	}

	/**
	 * Players can stand on an edge with only a part of their feet. Their position also arrives at the server a bit later,
	 * so it's behind a moving contraption.
	 */
	private static boolean isStandingOn(Entity entity, AbstractContraptionEntity contraption, Vec3 pos)
	{
		if (isSolid(contraption, pos)) { return true; }
		double radius = entity.getBbWidth() / 2.0;
		Vec3 movement = contraption.position().subtract(contraption.xo, contraption.yo, contraption.zo);
		int lagTicks = movement.lengthSqr() > 0.0001 && movement.lengthSqr() < 16.0 ? MAX_LAG_TICKS : 0;
		for (int i = 0; i <= lagTicks; i++)
		{
			Vec3 moved = pos.add(movement.scale(i));
			for (int x = -1; x <= 1; x++)
			{
				for (int z = -1; z <= 1; z++) { if (isSolid(contraption, moved.add(x * radius, 0.0, z * radius))) { return true; } }
			}
		}
		return false;
	}

	private static boolean isSolid(AbstractContraptionEntity contraption, Vec3 pos)
	{
		var info = contraption.getContraption().getBlocks().get(BlockPos.containing(contraption.toLocalVector(pos, 1.0f)));
		BlockState state = info != null ? info.state() : null;
		return state != null && !state.getCollisionShape(contraption.level(), BlockPos.ZERO).isEmpty();
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		ContraptionPosition previous = (ContraptionPosition)previousAction;
		return !Objects.equals(contraption, previous.contraption) || pos.distanceToSqr(previous.pos) > PRECISION * PRECISION;
	}

	@Override public boolean shouldBeInitialized()
	{
		return contraption != null;
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addBoolean(contraption != null);
		if (contraption == null) { return; }
		contraption.write(writer);
		writer.addDouble(pos.x);
		writer.addDouble(pos.y);
		writer.addDouble(pos.z);
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		Entity entity = ctx.getEntity();
		if (entity == null || ContraptionPlayback.isMoved(ctx)) { return Result.IGNORED; }

		ContraptionPlayback.setPosition(entity, contraption != null ? this : null, ctx);
		return Result.OK;
	}

	/** Does nothing if the contraption doesn't exist right now, so the entity stays where it was recorded. */
	void apply(Entity entity)
	{
		if (entity.isPassenger()) { return; }
		AbstractContraptionEntity contraptionEntity = contraption.find(entity.level());
		if (contraptionEntity == null) { return; }
		Vec3 target = contraptionEntity.toGlobalVector(pos, 1.0f);
		ContraptionPlayback.Follow follow = isTrain(contraptionEntity) ? null : ContraptionPlayback.follow(entity);
		if (follow == null) { entity.setPos(target); return; }

		// players get the start of a contraption a bit later, so the actor waits for it (setting sync_with_contraption)
		boolean moving = follow.lastTarget != null && target.distanceToSqr(follow.lastTarget) > PRECISION * PRECISION;
		// only after it stood still for a while, a short stop while moving doesn't reach players either
		if (moving && !follow.wasMoving && follow.stillTicks >= MIN_STILL_TICKS) { follow.hold = ContraptionPlayback.delay(entity); }
		follow.stillTicks = moving ? 0 : follow.stillTicks + 1;
		follow.wasMoving = moving;
		follow.lastTarget = target;
		if (follow.hold > 0 && follow.lastPos != null)
		{
			follow.hold--;
			entity.setPos(follow.lastPos);
			return;
		}
		follow.hold = 0;
		follow.lastPos = target;
		entity.setPos(target);
	}

	/** Trains are sent to players every tick near playbacks, see TrainSync. */
	private static boolean isTrain(AbstractContraptionEntity contraption)
	{
		//? if >=1.21.11 {
		return contraption instanceof com.zurrtum.create.content.trains.entity.CarriageContraptionEntity;
		//?} elif <1.21.11 {
		/*return false;
		*///?}
	}
}
