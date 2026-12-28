//? if <1.20.2 {
/*package net.vowless.mocapwoodwalkers;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;

@Mod(MocapWoodwalkers.MOD_ID)
public class MocapWoodwalkersNeoForge
{
	public MocapWoodwalkersNeoForge()
	{
		if (!net.minecraftforge.fml.ModList.get().isLoaded("walkers")) { return; }
		MocapWoodwalkers.init();
		MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent event) ->
		{
			if (event.phase == TickEvent.Phase.END) { ActorMorphs.onEndTick(event.getServer()); }
		});
	}
}

*///?}