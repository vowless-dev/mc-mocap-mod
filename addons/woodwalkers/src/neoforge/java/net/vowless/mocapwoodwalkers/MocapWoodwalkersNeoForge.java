package net.vowless.mocapwoodwalkers;

import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
//? if >=1.20.6 {
import net.neoforged.neoforge.event.tick.ServerTickEvent;
//?} elif <1.20.6 {
/*import net.neoforged.neoforge.event.TickEvent;
*///?}

@Mod(MocapWoodwalkers.MOD_ID)
public class MocapWoodwalkersNeoForge
{
	public MocapWoodwalkersNeoForge()
	{
		if (!net.neoforged.fml.ModList.get().isLoaded("walkers")) { return; }
		MocapWoodwalkers.init();
		//? if >=1.20.6 {
		NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, (event) -> ActorMorphs.onEndTick(event.getServer()));
		//?} elif <1.20.6 {
		/*NeoForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent event) ->
		{
			if (event.phase == TickEvent.Phase.END) { ActorMorphs.onEndTick(event.getServer()); }
		});
		*///?}
	}
}
