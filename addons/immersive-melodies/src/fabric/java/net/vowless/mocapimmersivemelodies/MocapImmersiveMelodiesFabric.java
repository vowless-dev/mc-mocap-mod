package net.vowless.mocapimmersivemelodies;

import net.fabricmc.api.ModInitializer;

public class MocapImmersiveMelodiesFabric implements ModInitializer
{
	@Override public void onInitialize()
	{
		if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("immersive_melodies")) { return; }
		MocapImmersiveMelodies.init();
	}
}
