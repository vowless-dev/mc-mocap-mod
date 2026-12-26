package net.mt1006.mocap.fabric.events;

import net.minecraft.server.level.ServerPlayer;
import net.mt1006.mocap.events.EntityEvent;

public class EntityFabricEvent
{
	public static void onPlayerRespawn(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean keepInventory)
	{
		EntityEvent.onPlayerRespawn(oldPlayer, newPlayer);
	}
}
