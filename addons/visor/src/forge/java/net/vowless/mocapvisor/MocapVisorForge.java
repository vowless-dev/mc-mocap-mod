//? if >=1.20.2 {
package net.vowless.mocapvisor;

import net.minecraftforge.fml.common.Mod;

@Mod(MocapVisor.MOD_ID)
public class MocapVisorForge
{
	public MocapVisorForge()
	{
	//? if >=26.1 {
		if (!net.minecraftforge.fml.ModList.isLoaded("visor")) { return; } // static since Forge 26
	//?} elif <26.1 {
		/*if (!net.minecraftforge.fml.ModList.get().isLoaded("visor")) { return; }
	*///?}
		MocapVisor.init();
	}
}

//?}