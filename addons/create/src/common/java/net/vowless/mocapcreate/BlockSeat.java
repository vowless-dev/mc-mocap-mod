package net.vowless.mocapcreate;

//? if >=1.21.11 {
import com.zurrtum.create.content.contraptions.actors.seat.SeatBlock;
import com.zurrtum.create.content.contraptions.actors.seat.SeatEntity;
//?} elif <1.21.11 {
/*import com.simibubi.create.content.contraptions.actors.seat.SeatBlock;
import com.simibubi.create.content.contraptions.actors.seat.SeatEntity;
*///?}
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import org.jetbrains.annotations.Nullable;

/** Seat that is a normal block. */
public class BlockSeat implements MocapStateAction
{
	private final @Nullable BlockPos pos;

	private BlockSeat(@Nullable BlockPos pos)
	{
		this.pos = pos;
	}

	public BlockSeat(Reader reader)
	{
		pos = reader.readBoolean() ? new BlockPos(reader.readInt(), reader.readInt(), reader.readInt()) : null;
	}

	public static BlockSeat fromEntity(Entity entity)
	{
		return new BlockSeat(entity.getVehicle() instanceof SeatEntity seat ? seat.blockPosition() : null);
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		return !java.util.Objects.equals(pos, ((BlockSeat)previousAction).pos);
	}

	@Override public boolean shouldBeInitialized()
	{
		return pos != null;
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addBoolean(pos != null);
		if (pos == null) { return; }
		writer.addInt(pos.getX());
		writer.addInt(pos.getY());
		writer.addInt(pos.getZ());
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		Entity entity = ctx.getEntity();
		if (entity == null) { return Result.IGNORED; }
		var seats = pos != null ? ctx.getTransformer().transformBlockPos(pos, false) : null;
		ContraptionPlayback.setBlockSeat(entity, seats != null && !seats.isEmpty() ? seats.get(0) : null);
		return Result.OK;
	}

	/** Called every tick, as a seat on a contraption can become a block a bit later than in the recording. */
	static void apply(Entity entity, BlockPos seat)
	{
		if (entity.getVehicle() instanceof SeatEntity vehicle && vehicle.blockPosition().equals(seat)) { return; }
		if (!(entity.level().getBlockState(seat).getBlock() instanceof SeatBlock) || SeatBlock.isSeatOccupied(entity.level(), seat)) { return; }
		SeatBlock.sitDown(entity.level(), seat, entity);
	}
}
