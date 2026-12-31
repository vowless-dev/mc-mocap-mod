//? if >=1.20.2 {
package net.vowless.mocapvivecraft;

import net.minecraftforge.fml.common.Mod;

@Mod(MocapVivecraft.MOD_ID)
public class MocapVivecraftForge
{
	public MocapVivecraftForge()
	{
	//? if >=26.1 {
		if (!net.minecraftforge.fml.ModList.isLoaded("vivecraft")) { return; } // static since Forge 26
	//?} elif <26.1 {
		/*if (!net.minecraftforge.fml.ModList.get().isLoaded("vivecraft")) { return; }
	*///?}
		MocapVivecraft.init();
	}
}

//?}