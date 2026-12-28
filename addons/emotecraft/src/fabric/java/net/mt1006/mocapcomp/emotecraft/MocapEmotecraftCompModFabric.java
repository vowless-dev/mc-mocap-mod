package net.mt1006.mocapcomp.emotecraft;

import net.fabricmc.api.ModInitializer;

public class MocapEmotecraftCompModFabric implements ModInitializer
{
	@Override public void onInitialize()
	{
		if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("emotecraft")) { return; }
		MocapEmotecraftCompMod.init();
	}
}
