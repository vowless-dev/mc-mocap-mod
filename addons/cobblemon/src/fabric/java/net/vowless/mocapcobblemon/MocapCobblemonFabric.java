package net.vowless.mocapcobblemon;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;

public class MocapCobblemonFabric implements ModInitializer
{
	@Override public void onInitialize()
	{
		if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("cobblemon")) { return; }
		ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> MocapCobblemon.onEntityLoad(entity));
	}
}
