//? if <1.20.2 {
/*package net.vowless.mocapimmersivemelodies;

import net.minecraftforge.fml.common.Mod;

@Mod(MocapImmersiveMelodies.MOD_ID)
public class MocapImmersiveMelodiesNeoForge
{
	public MocapImmersiveMelodiesNeoForge()
	{
		if (!net.minecraftforge.fml.ModList.get().isLoaded("immersive_melodies")) { return; }
		MocapImmersiveMelodies.init();
	}
}

*///?}