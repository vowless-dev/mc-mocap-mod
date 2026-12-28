package net.vowless.mocapvs;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;

@Mod(MocapVS.MOD_ID)
public class MocapVSNeoForge
{
	public MocapVSNeoForge()
	{
		if (!net.minecraftforge.fml.ModList.get().isLoaded("valkyrienskies")) { return; }
		MocapVS.init();
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, MocapVSNeoForge::onTick); // after mocap
		MinecraftForge.EVENT_BUS.addListener(MocapVSNeoForge::onServerStopped);
	}

	private static void onTick(TickEvent.ServerTickEvent event)
	{
		if (event.phase == TickEvent.Phase.END) { ShipPlayback.onEndTick(); }
	}

	private static void onServerStopped(ServerStoppedEvent event)
	{
		ShipPlayback.onServerStop();
	}
}
