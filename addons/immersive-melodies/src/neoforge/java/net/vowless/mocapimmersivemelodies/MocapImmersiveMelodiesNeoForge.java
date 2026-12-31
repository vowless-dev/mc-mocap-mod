package net.vowless.mocapimmersivemelodies;

import net.neoforged.fml.common.Mod;

@Mod(MocapImmersiveMelodies.MOD_ID)
public class MocapImmersiveMelodiesNeoForge
{
	public MocapImmersiveMelodiesNeoForge()
	{
		if (!net.neoforged.fml.ModList.get().isLoaded("immersive_melodies")) { return; }
		MocapImmersiveMelodies.init();
	}
}
