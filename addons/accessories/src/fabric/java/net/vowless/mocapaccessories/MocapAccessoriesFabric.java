package net.vowless.mocapaccessories;

import net.fabricmc.api.ModInitializer;

public class MocapAccessoriesFabric implements ModInitializer
{
	@Override public void onInitialize()
	{
		if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("accessories")) { return; }
		MocapAccessories.init();
	}
}
