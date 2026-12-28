package net.vowless.mocapbackpack;

import net.fabricmc.api.ModInitializer;

public class MocapBackpackFabric implements ModInitializer
{
	@Override public void onInitialize()
	{
		if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("travelersbackpack")) { return; }
		MocapBackpack.init(new BackpackAccessFabric());
	}
}
