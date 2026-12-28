//? if >=26.1 {
package net.vowless.mocaptrinkets;

import net.fabricmc.api.ModInitializer;

public class MocapTrinketsFabric implements ModInitializer
{
	@Override public void onInitialize()
	{
		if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("trinkets_updated")) { return; }
		MocapTrinkets.init();
	}
}

//?}