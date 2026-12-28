package net.vowless.mocapsable;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@Mod(MocapSable.MOD_ID)
public class MocapSableNeoForge
{
	public MocapSableNeoForge()
	{
		if (!net.neoforged.fml.ModList.get().isLoaded("sable")) { return; }
		MocapSable.init();
		NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ServerTickEvent.Post.class, (event) -> StructurePlayback.onEndTick()); // after mocap
		NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, (event) -> StructurePlayback.onServerStop());
	}
}
