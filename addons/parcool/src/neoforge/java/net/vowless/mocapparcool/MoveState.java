package net.vowless.mocapparcool;

//? if >=1.21.3 {
import com.alrex.parcool.common.action.Action;
import com.alrex.parcool.common.action.impl.ChargeJump;
import com.alrex.parcool.common.attachment.common.Parkourability;
//?} elif <1.21.3 {
/*import com.alrex.parcool.api.action.Action;
import com.alrex.parcool.api.action.ContinuableAction;
import com.alrex.parcool.common.Parkourability;
*///?}
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

//? if >=1.21.3 {
/** Moves a player is doing right now, including the ones that started in this tick and already ended. */
public class MoveState implements MocapStateAction
//?} elif <1.21.3 {
/*/^* Moves a player is doing right now, including the ones that started or ended in this tick. ^/
public class MoveState implements MocapStateAction
*///?}
{
	private static final int DOING = 1, STARTED = 2;
	private final List<Move> moves = new ArrayList<>();

	private MoveState() {}

	public MoveState(Reader reader)
	{
		int count = reader.readPackedInt();
		for (int i = 0; i < count; i++)
		{
			//? if >=1.21.3 {
			String name = reader.readString();
			//?} elif <1.21.3 {
			/*String id = reader.readString();
			*///?}
			int flags = reader.readByte();
			//? if >=1.21.3 {
			moves.add(new Move(name, (flags & DOING) != 0, (flags & STARTED) != 0, readData(reader), readData(reader)));
			//?} elif <1.21.3 {
			/*byte[] data = new byte[reader.readPackedInt()];
			for (int j = 0; j < data.length; j++) { data[j] = reader.readByte(); }
			moves.add(new Move(id, (flags & DOING) != 0, (flags & STARTED) != 0, data));
			*///?}
		}
	}

	/** Players send their moves between ticks and ParCool counts ticks before this is called, so after the first tick it's always 1. */
	public static @Nullable MoveState fromEntity(Entity entity)
	{
		if (!(entity instanceof Player player)) { return null; }
		MoveState state = new MoveState();
		//? if >=1.21.3 {
		for (Action action : Parkourability.get(player).getList())
		//?} elif <1.21.3 {
		/*Parkourability parkourability = Parkourability.get(player);
		if (parkourability == null) { return state; }

		for (Action action : parkourability.getActions())
		*///?}
		{
			//? if >=1.21.3 {
			boolean started = action.getTickFromLastStarted() == 1;
			boolean charging = action instanceof ChargeJump chargeJump && chargeJump.isCharging(); // visible before the jump
			if (!action.isDoing() && !started && !charging) { continue; }
			state.moves.add(new Move(action.getClass().getSimpleName(), action.isDoing(), started, ReceivedData.getStart(player, action), ReceivedData.getState(player, action)));
			//?} elif <1.21.3 {
			/*boolean started = action.getTickSinceStarted() == 1;
			boolean doing = false, ended = false;
			if (action instanceof ContinuableAction continuableAction)
			{
				doing = continuableAction.isDoing();
				ended = !doing && continuableAction.getNotDoingTick() == 1;
			}
			if (doing || started || ended) { state.moves.add(new Move(action.getEntry().id().toString(), doing, started, MoveData.read(action))); }
			*///?}
		}
		return state;
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		MoveState previous = (MoveState)previousAction;
		if (moves.stream().anyMatch(Move::started)) { return true; }

		// saved again without it, otherwise a recording trimmed after a jump would begin with it
		if (previous.moves.stream().anyMatch((m) -> m.started && !m.doing)) { return true; }

		//? if >=1.21.3 {
		if (moves.size() != previous.moves.size()) { return true; }
		for (int i = 0; i < moves.size(); i++)
		//?} elif <1.21.3 {
		/*List<Move> current = moves.stream().filter(Move::doing).toList();
		List<Move> old = previous.moves.stream().filter(Move::doing).toList();
		if (current.size() != old.size()) { return true; }
		for (int i = 0; i < current.size(); i++)
		*///?}
		{
			//? if >=1.21.3 {
			Move move = moves.get(i), old = previous.moves.get(i);
			if (!move.name.equals(old.name) || move.doing != old.doing || !Arrays.equals(move.start, old.start) || !Arrays.equals(move.state, old.state)) { return true; }
			//?} elif <1.21.3 {
			/*if (!current.get(i).id.equals(old.get(i).id) || !Arrays.equals(current.get(i).data, old.get(i).data)) { return true; }
			*///?}
		}
		return false;
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addPackedInt(moves.size());
		for (Move move : moves)
		{
			//? if >=1.21.3 {
			writer.addString(move.name);
			//?} elif <1.21.3 {
			/*writer.addString(move.id);
			*///?}
			writer.addByte((byte)((move.doing ? DOING : 0) | (move.started ? STARTED : 0)));
			//? if >=1.21.3 {
			writeData(writer, move.start);
			writeData(writer, move.state);
			//?} elif <1.21.3 {
			/*writer.addPackedInt(move.data.length);
			for (byte b : move.data) { writer.addByte(b); }
			*///?}
		}
	//? if >=1.21.3 {
	}

	private static byte[] readData(Reader reader)
	{
		byte[] data = new byte[reader.readPackedInt()];
		for (int i = 0; i < data.length; i++) { data[i] = reader.readByte(); }
		return data;
	}

	private static void writeData(Writer writer, byte[] data)
	{
		writer.addPackedInt(data.length);
		for (byte b : data) { writer.addByte(b); }
	//?}
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (!(ctx.getEntity() instanceof Player actor)) { return Result.IGNORED; }
		MovePlayback.play(actor, moves, ctx.getTransformer());
		return Result.OK;
	}

	//? if >=1.21.3 {
	/**
	 * @param doing false if it already ended, or if the player is only charging a jump
	 * @param start values sent when it started
	 * @param state values that can change every tick
	 */
	public record Move(String name, boolean doing, boolean started, byte[] start, byte[] state) {}
	//?} elif <1.21.3 {
	/*public record Move(String id, boolean doing, boolean started, byte[] data) {}
	*///?}
}
