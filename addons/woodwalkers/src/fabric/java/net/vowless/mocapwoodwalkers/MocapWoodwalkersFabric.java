package net.vowless.mocapwoodwalkers;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

public class MocapWoodwalkersFabric implements ModInitializer
{
	@Override public void onInitialize()
	{
		if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("walkers")) { return; }
		MocapWoodwalkers.init();
		ServerTickEvents.END_SERVER_TICK.register(ActorMorphs::onEndTick);
	}
}
