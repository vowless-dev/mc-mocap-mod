package net.vowless.mocapdoabarrelroll;

import net.fabricmc.api.ModInitializer;

public class MocapDoaBarrelRollFabric implements ModInitializer
{
	@Override public void onInitialize()
	{
		if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("do_a_barrel_roll")) { return; }
		MocapDoaBarrelRoll.init();
	}
}
