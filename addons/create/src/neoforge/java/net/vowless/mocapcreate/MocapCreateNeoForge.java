package net.vowless.mocapcreate;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@Mod(MocapCreate.MOD_ID)
public class MocapCreateNeoForge
{
	public MocapCreateNeoForge()
	{
		if (!net.neoforged.fml.ModList.get().isLoaded("create")) { return; }
		MocapCreate.init();
		NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ServerTickEvent.Post.class, (event) -> ContraptionPlayback.onEndTick()); // after mocap
		NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, (event) -> ContraptionPlayback.onServerStop());
	}
}
