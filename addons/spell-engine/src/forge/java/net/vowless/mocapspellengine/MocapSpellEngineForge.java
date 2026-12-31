//? if >=1.20.2 {
package net.vowless.mocapspellengine;

import net.minecraftforge.fml.common.Mod;

@Mod(MocapSpellEngine.MOD_ID)
public class MocapSpellEngineForge
{
	public MocapSpellEngineForge()
	{
	//? if >=26.1 {
		if (!net.minecraftforge.fml.ModList.isLoaded("spell_engine")) { return; } // static since Forge 26
	//?} elif <26.1 {
		/*if (!net.minecraftforge.fml.ModList.get().isLoaded("spell_engine")) { return; }
	*///?}
		MocapSpellEngine.init();
	}
}

//?}