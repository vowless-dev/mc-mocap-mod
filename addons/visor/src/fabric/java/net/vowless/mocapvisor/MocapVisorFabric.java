package net.vowless.mocapvisor;

import net.fabricmc.api.ModInitializer;

public class MocapVisorFabric implements ModInitializer
{
	@Override public void onInitialize()
	{
		if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("visor")) { return; }
		MocapVisor.init();
	}
}
