//? if >=1.20.4 {
package net.vowless.mocapcarryon;

import net.minecraftforge.fml.common.Mod;

@Mod(MocapCarryOn.MOD_ID)
public class MocapCarryOnForge
{
	public MocapCarryOnForge()
	{
	//? if >=26.1 {
		if (!net.minecraftforge.fml.ModList.isLoaded("carryon")) { return; } // static since Forge 26
	//?} elif <26.1 {
		/*if (!net.minecraftforge.fml.ModList.get().isLoaded("carryon")) { return; }
	*///?}
		MocapCarryOn.init();
	//? if >=1.21.8 && <26.3 {
		/*CarryOnTracking.register(); // its own class, so Carry On's classes are only loaded when Carry On is installed
	*///?}
	}
}

//?}
