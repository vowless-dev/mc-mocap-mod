package net.vowless.mocapcreate;

//? if >=1.21.11 {
import com.zurrtum.create.content.contraptions.AbstractContraptionEntity;
import com.zurrtum.create.content.contraptions.ControlledContraptionEntity;
import com.zurrtum.create.content.trains.entity.CarriageContraptionEntity;
//?} elif <1.21.11 {
/*import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.ControlledContraptionEntity;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
*///?}
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.UUID;

/**
 * Finds the same contraption again. Create makes a new entity each time a contraption starts moving or a train gets loaded,
 * so the UUID of the entity is only used if there's nothing better.
 */
public record ContraptionId(Type type, @Nullable UUID uuid, int carriage, @Nullable BlockPos controller)
{
	private static final @Nullable Field CONTROLLER_FIELD = findControllerField();

	public static ContraptionId of(AbstractContraptionEntity contraption)
	{
		if (contraption instanceof CarriageContraptionEntity train && train.trainId != null)
		{
			return new ContraptionId(Type.TRAIN, train.trainId, train.carriageIndex, null);
		}
		BlockPos controller = getController(contraption);
		return controller != null
				? new ContraptionId(Type.CONTROLLED, null, 0, controller)
				: new ContraptionId(Type.ENTITY, contraption.getUUID(), 0, null);
	}

	public static ContraptionId read(MocapAction.Reader reader)
	{
		Type type = Type.values()[reader.readByte()];
		if (type == Type.CONTROLLED) { return new ContraptionId(type, null, 0, new BlockPos(reader.readInt(), reader.readInt(), reader.readInt())); }
		UUID uuid = new UUID(reader.readLong(), reader.readLong());
		return new ContraptionId(type, uuid, type == Type.TRAIN ? reader.readInt() : 0, null);
	}

	public void write(MocapAction.Writer writer)
	{
		writer.addByte((byte)type.ordinal());
		if (controller != null)
		{
			writer.addInt(controller.getX());
			writer.addInt(controller.getY());
			writer.addInt(controller.getZ());
			return;
		}
		writer.addLong(uuid.getMostSignificantBits());
		writer.addLong(uuid.getLeastSignificantBits());
		if (type == Type.TRAIN) { writer.addInt(carriage); }
	}

	/** @return null if it doesn't exist or doesn't move right now */
	public @Nullable AbstractContraptionEntity find(Level level)
	{
		if (!(level instanceof ServerLevel serverLevel)) { return null; }
		if (type == Type.ENTITY) { return serverLevel.getEntity(uuid) instanceof AbstractContraptionEntity contraption ? contraption : null; }

		for (Entity entity : serverLevel.getAllEntities())
		{
			if (entity instanceof AbstractContraptionEntity contraption && contraption.isAlive() && equals(of(contraption))) { return contraption; }
		}
		return null;
	}

	private static @Nullable BlockPos getController(AbstractContraptionEntity contraption)
	{
		if (CONTROLLER_FIELD == null || !(contraption instanceof ControlledContraptionEntity)) { return null; }
		try { return (BlockPos)CONTROLLER_FIELD.get(contraption); }
		catch (IllegalAccessException e) { return null; }
	}

	private static @Nullable Field findControllerField()
	{
		try
		{
			Field field = ControlledContraptionEntity.class.getDeclaredField("controllerPos");
			field.setAccessible(true);
			return field;
		}
		catch (ReflectiveOperationException | RuntimeException e)
		{
			MocapCreate.LOGGER.warn("Failed to access positions of controllers, contraptions won't be found after they stopped", e);
			return null;
		}
	}

	public enum Type { ENTITY, TRAIN, CONTROLLED }
}
