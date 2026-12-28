package net.vowless.mocapcreate;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;

@Mod(MocapCreate.MOD_ID)
public class MocapCreateNeoForge
{
	public MocapCreateNeoForge()
	{
		if (!net.minecraftforge.fml.ModList.get().isLoaded("create")) { return; }
		MocapCreate.init();
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, MocapCreateNeoForge::onTick); // after mocap
		MinecraftForge.EVENT_BUS.addListener(MocapCreateNeoForge::onServerStopped);
	}

	private static void onTick(TickEvent.ServerTickEvent event)
	{
		if (event.phase == TickEvent.Phase.END) { ContraptionPlayback.onEndTick(); }
	}

	private static void onServerStopped(ServerStoppedEvent event)
	{
		ContraptionPlayback.onServerStop();
	}
}
