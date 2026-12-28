package net.vowless.mocapparcool;

//? if <1.21.3 {
/*import com.alrex.parcool.api.action.Action;
import com.alrex.parcool.api.action.ActionEntry;
import com.alrex.parcool.api.action.SynchronizedProperty;
import com.alrex.parcool.common.Parkourability;
import com.alrex.parcool.common.action.InteractingWallDirection;
import com.alrex.parcool.common.action.ParCoolActions;
import com.alrex.parcool.common.network.ActionGroupStatePacket;
*///?}
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.mt1006.mocap.api.v1.extension.MocapPositionTransformer;
//? if <1.21.3 {
/*import net.vowless.mocapparcool.mixin.SynchronizedDataHolderAccessor;
*///?}
import org.jetbrains.annotations.Nullable;

//? if >=1.21.3 {
import java.nio.BufferOverflowException;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
//?} elif <1.21.3 {
/*import java.util.Arrays;
import java.util.Comparator;
*///?}

//? if >=1.21.3 {
/** Moves recorded values to where the playback is. They are in the format ParCool uses to send them, names of moves are names of their classes. */
public class MoveData
//?} elif <1.21.3 {
/*/^* Values that belong to a move, like the side of the wall. They are kept in the format ParCool uses to send them. ^/
public class MoveData
*///?}
{
	//? if >=1.21.3 {
	private static final int HIDING_AREA = 2, HIDING_POINT = HIDING_AREA + 6 * Integer.BYTES;
	//?} elif <1.21.3 {
	/*private static final byte[] EMPTY = new byte[0];
	*///?}

	//? if >=1.21.3 {
	/** Values sent when a move starts. */
	static byte[] transformStart(String move, byte[] data, MocapPositionTransformer transformer)
	//?} elif <1.21.3 {
	/*/^* ParCool only packs values that changed, so all of them have to be marked. ^/
	public static byte[] read(Action action)
	*///?}
	{
		//? if >=1.21.3 {
		return transform(data, (buffer) ->
		//?} elif <1.21.3 {
		/*SynchronizedProperty<?>[] properties = getProperties(action);
		if (properties.length == 0) { return EMPTY; }

		boolean[] dirty = new boolean[properties.length];
		for (int i = 0; i < properties.length; i++)
		*///?}
		{
			//? if >=1.21.3 {
			switch (move)
			{
				case "CatLeap", "ClingToCliff", "Slide", "QuickTurn" -> transformHorizontal(buffer, transformer);
				case "HorizontalWallRun" ->
				{
					swap(buffer, 0, 1, transformer); // side of the wall
					transformHorizontal(buffer, transformer);
					transformHorizontal(buffer, transformer);
				}
				case "Dodge", "Roll" ->
				{
					buffer.position(Integer.BYTES - 1); // left and right, numbers are big-endian
					swap(buffer, 2, 3, transformer);
				}
				case "Vault" ->
				{
					swap(buffer, 0, 1, transformer);
					transformDirection(buffer, transformer);
				}
				case "VerticalWallRun" ->
				{
					buffer.position(Double.BYTES + Float.BYTES);
					transformDirection(buffer, transformer);
				}
				case "WallJump" ->
				{
					transformDirection(buffer, transformer);
					transformHorizontal(buffer, transformer);
					swap(buffer, 1, 2, transformer);
				}
				case "RideZipline" ->
				{
					Vec3 offset = readVec(buffer);
					writeVec(buffer, transformer.transformPos(offset).subtract(transformer.transformPos(Vec3.ZERO)));
				}
				case "HideInBlock" ->
				{
					buffer.position(HIDING_AREA);
					transformArea(buffer, transformer);
					transformPos(buffer, transformer);
					transformPos(buffer, transformer);
					transformDirection(buffer, transformer);
				}
				default -> {}
			}
		});
			//?} elif <1.21.3 {
			/*dirty[i] = properties[i].isDirty();
			properties[i].setDirty(true);
		}
		ActionGroupStatePacket.Entry entry = action.getSynchronizedData().packToEntry(ActionGroupStatePacket.Type.DATA, action.getEntry());
		for (int i = 0; i < properties.length; i++) { properties[i].setDirty(dirty[i]); }
		return entry != null ? entry.data() : EMPTY;
			*///?}
	}

	//? if >=1.21.3 {
	/** Values that change during a move. */
	static byte[] transformState(String move, byte[] data, MocapPositionTransformer transformer)
	//?} elif <1.21.3 {
	/*/^* Moves recorded values to where the playback is. The decoder can't belong to a real player or actor, as its values get changed. ^/
	public static byte[] transform(Parkourability decoder, ActionEntry<?> entry, byte[] data, MocapPositionTransformer transformer)
	*///?}
	{
		//? if >=1.21.3 {
		if (!move.equals("HorizontalWallRun")) { return data; }
		return transform(data, (buffer) ->
		{
			float yaw = buffer.getFloat(0);
			buffer.putFloat(transformer.transformRotation(yaw));
		});
		//?} elif <1.21.3 {
		/*Action action = decoder.get(entry);
		SynchronizedProperty<?>[] properties = getProperties(action);
		if (data.length == 0 || properties.length == 0) { return data; }

		action.getSynchronizedData().acceptPacket(new ActionGroupStatePacket.Entry(ActionGroupStatePacket.Type.DATA, entry, data));
		for (int i = 0; i < properties.length; i++) { transform(properties[i], entry.id().toString(), i, transformer); }
		return read(action);
		*///?}
	}

	/** Where someone who hides in a block is standing. */
	//? if >=1.21.3 {
	static @Nullable Vec3 getHidingPoint(byte[] start)
	//?} elif <1.21.3 {
	/*public static @Nullable Vec3 getHidingPoint(Parkourability parkourability)
	*///?}
	{
		//? if >=1.21.3 {
		if (start.length < HIDING_POINT + 3 * Double.BYTES) { return null; }
		return readVec(ByteBuffer.wrap(start).position(HIDING_POINT));
		//?} elif <1.21.3 {
		/*return getProperties(parkourability.get(ParCoolActions.HIDE_IN_BLOCK))[2].get() instanceof Vec3 point ? point : null;
		*///?}
	}

	//? if >=1.21.3 {
	private interface Transformation
	//?} elif <1.21.3 {
	/*private static SynchronizedProperty<?>[] getProperties(Action action)
	*///?}
	{
		//? if >=1.21.3 {
		void apply(ByteBuffer buffer);
		//?} elif <1.21.3 {
		/*return ((SynchronizedDataHolderAccessor)action.getSynchronizedData()).mocap_parcool$getProperties();
		*///?}
	}

	//? if >=1.21.3 {
	private static byte[] transform(byte[] data, Transformation transformation)
	//?} elif <1.21.3 {
	/*@SuppressWarnings("unchecked")
	private static <T> void transform(SynchronizedProperty<T> property, String move, int index, MocapPositionTransformer transformer)
	*///?}
	{
		//? if >=1.21.3 {
		if (data.length == 0) { return data; }
		byte[] newData = data.clone();
		try { transformation.apply(ByteBuffer.wrap(newData)); }
		catch (BufferUnderflowException | BufferOverflowException | IndexOutOfBoundsException | IllegalArgumentException e) { return data; } // not sent by ParCool
		return newData;
		//?} elif <1.21.3 {
		/*T value = property.get();
		if (value == null) { return; }

		Object newValue = switch (value)
		{
			case InteractingWallDirection direction -> transformWall(direction, transformer);
			case Enum<?> constant -> transformEnum(constant, transformer);
			case Vec3 vec -> isPosition(move, index) ? transformer.transformPos(vec) : transformDirection(vec, transformer);
			case BlockPos pos -> BlockPos.containing(transformer.transformPos(Vec3.atCenterOf(pos)));
			case Float number when isRotation(move, index) -> transformer.transformRotation(number);
			case Float number when move.equals("parcool:grapple") && index == 3 -> number * getScale(transformer); // length of the rope
			case Boolean leftToWall when move.equals("parcool:horizontal_wall_run") && index == 1 -> leftToWall != isMirrored(transformer);
			case Byte left when move.equals("parcool:skydive") && index == 1 -> isMirrored(transformer) ? (byte)-left : left;
			default -> value;
		};
		property.set((T)newValue);
		*///?}
	}

	//? if >=1.21.3 {
	/** Reads without moving forward, so the new value can be written to the same place. */
	private static Vec3 readVec(ByteBuffer buffer)
	//?} elif <1.21.3 {
	/*private static boolean isPosition(String move, int index)
	*///?}
	{
		//? if >=1.21.3 {
		int pos = buffer.position();
		return new Vec3(buffer.getDouble(pos), buffer.getDouble(pos + Double.BYTES), buffer.getDouble(pos + 2 * Double.BYTES));
		//?} elif <1.21.3 {
		/*return (move.equals("parcool:grapple") || move.equals("parcool:hide_in_block")) && (index == 1 || index == 2);
		*///?}
	}

	//? if >=1.21.3 {
	private static void writeVec(ByteBuffer buffer, Vec3 vec)
	//?} elif <1.21.3 {
	/*private static boolean isRotation(String move, int index)
	*///?}
	{
		//? if >=1.21.3 {
		buffer.putDouble(vec.x).putDouble(vec.y).putDouble(vec.z);
		//?} elif <1.21.3 {
		/*return (move.equals("parcool:dodge") && index == 1) || (move.equals("parcool:long_jump") && index == 0);
		*///?}
	}

	//? if >=1.21.3 {
	private static void transformPos(ByteBuffer buffer, MocapPositionTransformer transformer)
	//?} elif <1.21.3 {
	/*private static InteractingWallDirection transformWall(InteractingWallDirection direction, MocapPositionTransformer transformer)
	*///?}
	{
		//? if >=1.21.3 {
		writeVec(buffer, transformer.transformPos(readVec(buffer)));
		//?} elif <1.21.3 {
		/*Vec3 vec = transformDirection(direction.asVec(), transformer);
		return Arrays.stream(InteractingWallDirection.values())
				.filter((d) -> d.isOblique() == direction.isOblique() && d.isProtrusion() == direction.isProtrusion())
				.max(Comparator.comparingDouble((d) -> d.asVec().dot(vec))).orElse(direction);
		*///?}
	}

	//? if >=1.21.3 {
	private static void transformDirection(ByteBuffer buffer, MocapPositionTransformer transformer)
	//?} elif <1.21.3 {
	/*/^* Enums of moves aren't public, so they are told apart by names. ^/
	private static Enum<?> transformEnum(Enum<?> constant, MocapPositionTransformer transformer)
	*///?}
	{
		//? if >=1.21.3 {
		writeVec(buffer, transformDirection(readVec(buffer), transformer));
	}

	/** Direction without height. */
	private static void transformHorizontal(ByteBuffer buffer, MocapPositionTransformer transformer)
	{
		int pos = buffer.position();
		Vec3 vec = transformDirection(new Vec3(buffer.getDouble(pos), 0.0, buffer.getDouble(pos + Double.BYTES)), transformer);
		buffer.putDouble(vec.x).putDouble(vec.z);
	}

	/** ParCool expects the lowest and the highest block. */
	private static void transformArea(ByteBuffer buffer, MocapPositionTransformer transformer)
	{
		int pos = buffer.position();
		BlockPos first = transformBlock(buffer, transformer), second = transformBlock(buffer, transformer);
		buffer.position(pos);
		buffer.putInt(Math.min(first.getX(), second.getX())).putInt(Math.min(first.getY(), second.getY())).putInt(Math.min(first.getZ(), second.getZ()));
		buffer.putInt(Math.max(first.getX(), second.getX())).putInt(Math.max(first.getY(), second.getY())).putInt(Math.max(first.getZ(), second.getZ()));
	}

	private static BlockPos transformBlock(ByteBuffer buffer, MocapPositionTransformer transformer)
	{
		BlockPos pos = new BlockPos(buffer.getInt(), buffer.getInt(), buffer.getInt());
		return BlockPos.containing(transformer.transformPos(Vec3.atCenterOf(pos)));
	}

	/** Replaces a value with the other one if the playback is mirrored, for example left with right. */
	private static void swap(ByteBuffer buffer, int first, int second, MocapPositionTransformer transformer)
	{
		int value = buffer.get(buffer.position());
		if (isMirrored(transformer)) { value = (value == first) ? second : (value == second ? first : value); }
		buffer.put((byte)value);
		//?} elif <1.21.3 {
		/*String name = switch (constant.name())
		{
			case "LEFT" -> isMirrored(transformer) ? "RIGHT" : "LEFT";
			case "RIGHT" -> isMirrored(transformer) ? "LEFT" : "RIGHT";
			case "X" -> isAxisSwapped(transformer) ? "Z" : "X";
			case "Z" -> isAxisSwapped(transformer) ? "X" : "Z";
			default -> constant.name();
		};
		for (Enum<?> other : constant.getDeclaringClass().getEnumConstants())
		{
			if (other.name().equals(name)) { return other; }
		}
		return constant;
		*///?}
	}

	private static Vec3 transformDirection(Vec3 vec, MocapPositionTransformer transformer)
	{
		return transformer.transformPos(vec).subtract(transformer.transformPos(Vec3.ZERO)).normalize().scale(vec.length());
	}

	private static boolean isMirrored(MocapPositionTransformer transformer)
	{
		Vec3 x = transformDirection(new Vec3(1.0, 0.0, 0.0), transformer);
		Vec3 z = transformDirection(new Vec3(0.0, 0.0, 1.0), transformer);
		return x.x * z.z - x.z * z.x < 0.0;
	}
//? if <1.21.3 {
/*
	private static boolean isAxisSwapped(MocapPositionTransformer transformer)
	{
		Vec3 x = transformDirection(new Vec3(1.0, 0.0, 0.0), transformer);
		return Math.abs(x.z) > Math.abs(x.x);
	}

	private static float getScale(MocapPositionTransformer transformer)
	{
		return (float)transformer.transformPos(new Vec3(1.0, 0.0, 0.0)).distanceTo(transformer.transformPos(Vec3.ZERO));
	}
*///?}
}
