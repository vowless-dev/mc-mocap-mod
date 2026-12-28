package net.vowless.mocapparcool;

//? if <1.20.2 {
/*import com.alrex.parcool.api.action.Action;
import com.alrex.parcool.api.action.ActionEntry;
import com.alrex.parcool.api.action.SynchronizedProperty;
import com.alrex.parcool.common.Parkourability;
import com.alrex.parcool.common.action.InteractingWallDirection;
import com.alrex.parcool.common.action.ParCoolActions;
import com.alrex.parcool.common.network.ActionGroupStatePacket;
import net.minecraft.core.BlockPos;
*///?}
import net.minecraft.world.phys.Vec3;
import net.mt1006.mocap.api.v1.extension.MocapPositionTransformer;
//? if <1.20.2 {
/*import net.vowless.mocapparcool.mixin.SynchronizedDataHolderAccessor;
import org.jetbrains.annotations.Nullable;
*///?}

//? if >=1.20.2 {
import java.nio.BufferOverflowException;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
//?} elif <1.20.2 {
/*import java.util.Arrays;
import java.util.Comparator;
*///?}

//? if >=1.20.2 {
/** Moves recorded values to where the playback is. They are in the format ParCool uses to send them, names of moves are names of their classes. */
public class MoveData
//?} elif <1.20.2 {
/*/^* Values that belong to a move, like the side of the wall. They are kept in the format ParCool uses to send them. ^/
public class MoveData
*///?}
{
	//? if >=1.20.2 {
	/** Values sent when a move starts. */
	static byte[] transformStart(String move, byte[] data, MocapPositionTransformer transformer)
	//?} elif <1.20.2 {
	/*private static final byte[] EMPTY = new byte[0];

	/^* ParCool only packs values that changed, so all of them have to be marked. ^/
	public static byte[] read(Action action)
	*///?}
	{
		//? if >=1.20.2 {
		return transform(data, (buffer) ->
		//?} elif <1.20.2 {
		/*SynchronizedProperty<?>[] properties = getProperties(action);
		if (properties.length == 0) { return EMPTY; }

		boolean[] dirty = new boolean[properties.length];
		for (int i = 0; i < properties.length; i++)
		*///?}
		{
			//? if >=1.20.4 {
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
					buffer.position(1);
					swap(buffer, 0, 1, transformer); // hand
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
				default -> {}
			}
		});
			//?} elif <1.20.2 {
			/*dirty[i] = properties[i].isDirty();
			properties[i].setDirty(true);
		}
		ActionGroupStatePacket.Entry entry = action.getSynchronizedData().packToEntry(ActionGroupStatePacket.Type.DATA, action.getEntry());
		for (int i = 0; i < properties.length; i++) { properties[i].setDirty(dirty[i]); }
		return entry != null ? entry.data() : EMPTY;
			*///?} elif =1.20.2 {
			/*switch (move)
			{
				case "ClingToCliff", "QuickTurn" -> transformHorizontal(buffer, transformer);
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
					buffer.position(1);
					swap(buffer, 0, 1, transformer); // hand
					transformDirection(buffer, transformer);
				}
				case "VerticalWallRun" ->
				{
					buffer.position(Double.BYTES + Float.BYTES);
					transformDirection(buffer, transformer);
				}
				case "WallJump" ->
				{
					transformHorizontal(buffer, transformer);
					transformHorizontal(buffer, transformer);
					swap(buffer, 1, 2, transformer);
				}
				default -> {}
			}
		});
			*///?}
	}

	//? if >=1.20.2 {
	/** Values that change during a move. */
	static byte[] transformState(String move, byte[] data, MocapPositionTransformer transformer)
	//?} elif <1.20.2 {
	/*/^* Moves recorded values to where the playback is. The decoder can't belong to a real player or actor, as its values get changed. ^/
	public static byte[] transform(Parkourability decoder, ActionEntry<?> entry, byte[] data, MocapPositionTransformer transformer)
	*///?}
	{
		//? if >=1.20.2 {
		if (!move.equals("HorizontalWallRun")) { return data; }
		return transform(data, (buffer) ->
		{
			float yaw = buffer.getFloat(0);
			buffer.putFloat(transformer.transformRotation(yaw));
		});
		//?} elif <1.20.2 {
		/*Action action = decoder.get(entry);
		SynchronizedProperty<?>[] properties = getProperties(action);
		if (data.length == 0 || properties.length == 0) { return data; }

		action.getSynchronizedData().acceptPacket(new ActionGroupStatePacket.Entry(ActionGroupStatePacket.Type.DATA, entry, data));
		for (int i = 0; i < properties.length; i++) { transform(properties[i], entry.id().toString(), i, transformer); }
		return read(action);
		*///?}
	}

	//? if >=1.20.2 {
	private interface Transformation
	//?} elif <1.20.2 {
	/*/^* Where someone who hides in a block is standing. ^/
	public static @Nullable Vec3 getHidingPoint(Parkourability parkourability)
	*///?}
	{
		//? if >=1.20.2 {
		void apply(ByteBuffer buffer);
		//?} elif <1.20.2 {
		/*return getProperties(parkourability.get(ParCoolActions.HIDE_IN_BLOCK))[2].get() instanceof Vec3 point ? point : null;
		*///?}
	}

	//? if >=1.20.2 {
	private static byte[] transform(byte[] data, Transformation transformation)
	//?} elif <1.20.2 {
	/*private static SynchronizedProperty<?>[] getProperties(Action action)
	*///?}
	{
		//? if >=1.20.2 {
		if (data.length == 0) { return data; }
		byte[] newData = data.clone();
		try { transformation.apply(ByteBuffer.wrap(newData)); }
		catch (BufferUnderflowException | BufferOverflowException | IndexOutOfBoundsException | IllegalArgumentException e) { return data; } // not sent by ParCool
		return newData;
		//?} elif <1.20.2 {
		/*return ((SynchronizedDataHolderAccessor)action.getSynchronizedData()).mocap_parcool$getProperties();
		*///?}
	}

	//? if >=1.20.2 {
	/** Reads without moving forward, so the new value can be written to the same place. */
	private static Vec3 readVec(ByteBuffer buffer)
	//?} elif <1.20.2 {
	/*@SuppressWarnings("unchecked")
	private static <T> void transform(SynchronizedProperty<T> property, String move, int index, MocapPositionTransformer transformer)
	*///?}
	{
		//? if >=1.20.2 {
		int pos = buffer.position();
		return new Vec3(buffer.getDouble(pos), buffer.getDouble(pos + Double.BYTES), buffer.getDouble(pos + 2 * Double.BYTES));
		//?} elif <1.20.2 {
		/*T value = property.get();
		if (value == null) { return; }

		Object newValue = value;
		if (value instanceof InteractingWallDirection direction) { newValue = transformWall(direction, transformer); }
		else if (value instanceof Enum<?> constant) { newValue = transformEnum(constant, transformer); }
		else if (value instanceof Vec3 vec) { newValue = isPosition(move, index) ? transformer.transformPos(vec) : transformDirection(vec, transformer); }
		else if (value instanceof BlockPos pos) { newValue = BlockPos.containing(transformer.transformPos(Vec3.atCenterOf(pos))); }
		else if (value instanceof Float number)
		{
			if (isRotation(move, index)) { newValue = transformer.transformRotation(number); }
			else if (move.equals("parcool:grapple") && index == 3) { newValue = number * getScale(transformer); } // length of the rope
		}
		else if (value instanceof Boolean leftToWall && move.equals("parcool:horizontal_wall_run") && index == 1) { newValue = leftToWall != isMirrored(transformer); }
		else if (value instanceof Byte left && move.equals("parcool:skydive") && index == 1) { newValue = isMirrored(transformer) ? (byte)-left : left; }
		property.set((T)newValue);
		*///?}
	}

	//? if >=1.20.2 {
	private static void transformDirection(ByteBuffer buffer, MocapPositionTransformer transformer)
	//?} elif <1.20.2 {
	/*private static boolean isPosition(String move, int index)
	*///?}
	{
		//? if >=1.20.2 {
		Vec3 vec = transformDirection(readVec(buffer), transformer);
		buffer.putDouble(vec.x).putDouble(vec.y).putDouble(vec.z);
		//?} elif <1.20.2 {
		/*return (move.equals("parcool:grapple") || move.equals("parcool:hide_in_block")) && (index == 1 || index == 2);
		*///?}
	}

	//? if >=1.20.2 {
	/** Direction without height. */
	private static void transformHorizontal(ByteBuffer buffer, MocapPositionTransformer transformer)
	//?} elif <1.20.2 {
	/*private static boolean isRotation(String move, int index)
	*///?}
	{
		//? if >=1.20.2 {
		int pos = buffer.position();
		Vec3 vec = transformDirection(new Vec3(buffer.getDouble(pos), 0.0, buffer.getDouble(pos + Double.BYTES)), transformer);
		buffer.putDouble(vec.x).putDouble(vec.z);
		//?} elif <1.20.2 {
		/*return (move.equals("parcool:dodge") && index == 1) || (move.equals("parcool:long_jump") && index == 0);
		*///?}
	}

	//? if >=1.20.2 {
	/** Replaces a value with the other one if the playback is mirrored, for example left with right. */
	private static void swap(ByteBuffer buffer, int first, int second, MocapPositionTransformer transformer)
	//?} elif <1.20.2 {
	/*private static InteractingWallDirection transformWall(InteractingWallDirection direction, MocapPositionTransformer transformer)
	*///?}
	{
		//? if >=1.20.2 {
		int value = buffer.get(buffer.position());
		if (isMirrored(transformer)) { value = (value == first) ? second : (value == second ? first : value); }
		buffer.put((byte)value);
		//?} elif <1.20.2 {
		/*Vec3 vec = transformDirection(direction.asVec(), transformer);
		return Arrays.stream(InteractingWallDirection.values())
				.filter((d) -> d.isOblique() == direction.isOblique() && d.isProtrusion() == direction.isProtrusion())
				.max(Comparator.comparingDouble((d) -> d.asVec().dot(vec))).orElse(direction);
	}

	/^* Enums of moves aren't public, so they are told apart by names. ^/
	private static Enum<?> transformEnum(Enum<?> constant, MocapPositionTransformer transformer)
	{
		String name = switch (constant.name())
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
//? if <1.20.2 {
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
