//? if >=1.20.2 {
package net.vowless.mocapimmersivemelodies;

import net.minecraftforge.fml.common.Mod;

@Mod(MocapImmersiveMelodies.MOD_ID)
public class MocapImmersiveMelodiesForge
{
	public MocapImmersiveMelodiesForge()
	{
	//? if >=26.1 {
		if (!net.minecraftforge.fml.ModList.isLoaded("immersive_melodies")) { return; } // static since Forge 26
	//?} elif <26.1 {
		/*if (!net.minecraftforge.fml.ModList.get().isLoaded("immersive_melodies")) { return; }
	*///?}
		MocapImmersiveMelodies.init();
	}
}

//?}