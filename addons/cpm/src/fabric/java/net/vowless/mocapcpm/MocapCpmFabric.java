package net.vowless.mocapcpm;

import net.fabricmc.api.ModInitializer;

public class MocapCpmFabric implements ModInitializer
{
	@Override public void onInitialize()
	{
		if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("cpm")) { return; }
		MocapCpm.init();
	}
}
