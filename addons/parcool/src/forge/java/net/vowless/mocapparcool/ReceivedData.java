//? if >=1.20.2 {
/*package net.vowless.mocapparcool;

import com.alrex.parcool.common.action.Action;
import com.alrex.parcool.common.action.ActionList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/^* Values that belong to moves, as they were sent by players. ParCool only passes them on to clients and forgets most of them. ^/
public class ReceivedData
{
	private static final byte[] EMPTY = new byte[0];
	private static final int MAX_LENGTH = 128; // ParCool itself can't send more
	private static final Map<Player, Map<Class<? extends Action>, ReceivedData>> PLAYERS = new WeakHashMap<>();
	private byte[] start = EMPTY, state = EMPTY;
	private int startTick = -1;

	/^* @param buffer number of the move, type of the entry, length and values, repeated for every entry ^/
	public static void add(ServerPlayer player, byte[] buffer)
	{
		Map<Class<? extends Action>, ReceivedData> moves = PLAYERS.computeIfAbsent(player, (p) -> new HashMap<>());
		ByteBuffer reader = ByteBuffer.wrap(buffer);
		try
		{
			while (reader.hasRemaining())
			{
				int id = reader.getShort(), type = reader.get(), length = reader.getInt();
				if (length < 0 || length > MAX_LENGTH || id < 0 || id >= ActionList.ACTIONS.size()) { return; }
				byte[] values = new byte[length];
				reader.get(values);

				ReceivedData data = moves.computeIfAbsent(ActionList.getByIndex(id), (a) -> new ReceivedData());
				if (type == MovePlayback.START)
				{
					data.start = values;
					data.startTick = player.server.getTickCount();
				}
				else if (type == MovePlayback.STATE) { data.state = values; }
			}
		}
		catch (BufferUnderflowException e) {} // not sent by ParCool
	}

	/^* Packets arrive between ticks. ^/
	static boolean isStarted(Player player, Action action)
	{
		ReceivedData data = get(player, action);
		return data != null && player.getServer() != null && data.startTick == player.getServer().getTickCount() - 1;
	}

	static byte[] getStart(Player player, Action action)
	{
		ReceivedData data = get(player, action);
		return data != null ? data.start : EMPTY;
	}

	/^* Can change at any time during a move. ^/
	static byte[] getState(Player player, Action action)
	{
		ReceivedData data = get(player, action);
		return data != null ? data.state : EMPTY;
	}

	private static ReceivedData get(Player player, Action action)
	{
		Map<Class<? extends Action>, ReceivedData> moves = PLAYERS.get(player);
		return moves != null ? moves.get(action.getClass()) : null;
	}
}

*///?}