//? if >=1.20.2 {
package net.vowless.mocapcpm;

import net.minecraftforge.fml.common.Mod;

@Mod(MocapCpm.MOD_ID)
public class MocapCpmForge
{
	public MocapCpmForge()
	{
	//? if >=26.1 {
		if (!net.minecraftforge.fml.ModList.isLoaded("cpm")) { return; } // static since Forge 26
	//?} elif <26.1 {
		/*if (!net.minecraftforge.fml.ModList.get().isLoaded("cpm")) { return; }
	*///?}
		MocapCpm.init();
	}
}

//?}