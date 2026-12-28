package net.vowless.mocapcarryon;

import net.fabricmc.api.ModInitializer;

public class MocapCarryOnFabric implements ModInitializer
{
	@Override public void onInitialize()
	{
		if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("carryon")) { return; }
		MocapCarryOn.init();
	}
}
