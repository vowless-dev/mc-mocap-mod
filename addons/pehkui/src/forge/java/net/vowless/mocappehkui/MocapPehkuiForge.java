//? if >=1.20.2 {
package net.vowless.mocappehkui;

import net.minecraftforge.fml.common.Mod;

@Mod(MocapPehkui.MOD_ID)
public class MocapPehkuiForge
{
	public MocapPehkuiForge()
	{
	//? if >=26.1 {
		if (!net.minecraftforge.fml.ModList.isLoaded("pehkui")) { return; } // static since Forge 26
	//?} elif <26.1 {
		/*if (!net.minecraftforge.fml.ModList.get().isLoaded("pehkui")) { return; }
	*///?}
		MocapPehkui.init();
	}
}

//?}