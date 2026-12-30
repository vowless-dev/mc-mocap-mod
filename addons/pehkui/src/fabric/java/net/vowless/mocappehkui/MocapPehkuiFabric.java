package net.vowless.mocappehkui;

import net.fabricmc.api.ModInitializer;

public class MocapPehkuiFabric implements ModInitializer
{
	@Override public void onInitialize()
	{
		if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("pehkui")) { return; }
		MocapPehkui.init();
	}
}
