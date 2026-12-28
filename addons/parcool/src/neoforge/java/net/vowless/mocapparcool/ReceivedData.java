//? if >=1.21.3 {
package net.vowless.mocapparcool;

import com.alrex.parcool.common.action.Action;
import com.alrex.parcool.common.network.payload.ActionStatePayload;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/** Values that belong to moves, as they were sent by players. ParCool only passes them on to clients and forgets most of them. */
public class ReceivedData
{
	private static final byte[] EMPTY = new byte[0];
	private static final int MAX_LENGTH = 128; // ParCool itself can't send more
	private static final Map<Player, Map<Class<? extends Action>, ReceivedData>> PLAYERS = new WeakHashMap<>();
	private byte[] start = EMPTY, state = EMPTY;

	public static void add(Player player, Iterable<ActionStatePayload.Entry> entries)
	{
		Map<Class<? extends Action>, ReceivedData> moves = PLAYERS.computeIfAbsent(player, (p) -> new HashMap<>());
		for (ActionStatePayload.Entry entry : entries)
		{
			if (entry.data().length > MAX_LENGTH) { continue; }
			ReceivedData data = moves.computeIfAbsent(entry.action(), (a) -> new ReceivedData());
			switch (entry.type())
			{
				case Start -> data.start = entry.data();
				case Normal -> data.state = entry.data();
				case Finish -> {}
			}
		}
	}

	static byte[] getStart(Player player, Action action)
	{
		ReceivedData data = get(player, action);
		return data != null ? data.start : EMPTY;
	}

	/** Can change at any time during a move. */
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

//?}