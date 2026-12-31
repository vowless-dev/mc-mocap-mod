package net.vowless.mocapvivecraft;

import net.fabricmc.api.ModInitializer;

public class MocapVivecraftFabric implements ModInitializer
{
	@Override public void onInitialize()
	{
		if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("vivecraft")) { return; }
		MocapVivecraft.init();
	}
}
