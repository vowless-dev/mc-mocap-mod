package net.vowless.mocapbettercombat;

import net.fabricmc.api.ModInitializer;

public class MocapBetterCombatFabric implements ModInitializer
{
	@Override public void onInitialize()
	{
		if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("bettercombat")) { return; }
		MocapBetterCombat.init();
	}
}
