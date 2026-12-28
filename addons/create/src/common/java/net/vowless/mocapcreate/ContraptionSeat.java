package net.vowless.mocapcreate;

//? if >=1.21.11 {
import com.zurrtum.create.content.contraptions.AbstractContraptionEntity;
//?} elif <1.21.11 {
/*import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
*///?}
import net.minecraft.world.entity.Entity;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import org.jetbrains.annotations.Nullable;

/** Seat on a contraption or train, for example the one of the driver. */
public class ContraptionSeat implements MocapStateAction
{
	private final @Nullable ContraptionId contraption;
	private final int seat;

	private ContraptionSeat(@Nullable ContraptionId contraption, int seat)
	{
		this.contraption = contraption;
		this.seat = seat;
	}

	public ContraptionSeat(Reader reader)
	{
		contraption = reader.readBoolean() ? ContraptionId.read(reader) : null;
		seat = contraption != null ? reader.readInt() : 0;
	}

	public static ContraptionSeat fromEntity(Entity entity)
	{
		if (entity.getVehicle() instanceof AbstractContraptionEntity vehicle && vehicle.getContraption() != null)
		{
			Integer seat = vehicle.getContraption().getSeatMapping().get(entity.getUUID());
			if (seat != null) { return new ContraptionSeat(ContraptionId.of(vehicle), seat); }
		}
		return new ContraptionSeat(null, 0);
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		ContraptionSeat previous = (ContraptionSeat)previousAction;
		return seat != previous.seat || !java.util.Objects.equals(contraption, previous.contraption);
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
		writer.addInt(seat);
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		Entity entity = ctx.getEntity();
		if (entity == null || ContraptionPlayback.isMoved(ctx)) { return Result.IGNORED; }

		ContraptionPlayback.setSeat(entity, contraption != null ? this : null);
		return Result.OK;
	}

	/** Called every tick, as the contraption can also start moving later than in the recording. */
	void apply(Entity entity)
	{
		if (entity.getVehicle() instanceof AbstractContraptionEntity vehicle)
		{
			vehicle.positionRider(entity); // mocap moved it to where it was recorded
			return;
		}
		AbstractContraptionEntity contraptionEntity = contraption.find(entity.level());
		if (contraptionEntity == null || contraptionEntity.getContraption() == null) { return; }
		if (seat < 0 || seat >= contraptionEntity.getContraption().getSeats().size()) { return; }
		if (contraptionEntity.getContraption().getSeatMapping().containsValue(seat)) { return; } // someone else sits there

		contraptionEntity.addSittingPassenger(entity, seat);
	}
}
