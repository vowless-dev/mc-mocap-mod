//? if >=1.20.2 {
package net.vowless.mocapdoabarrelroll;

import net.minecraftforge.fml.common.Mod;

@Mod(MocapDoaBarrelRoll.MOD_ID)
public class MocapDoaBarrelRollForge
{
	public MocapDoaBarrelRollForge()
	{
	//? if >=26.1 {
		if (!net.minecraftforge.fml.ModList.isLoaded("do_a_barrel_roll")) { return; } // static since Forge 26
	//?} elif <26.1 {
		/*if (!net.minecraftforge.fml.ModList.get().isLoaded("do_a_barrel_roll")) { return; }
	*///?}
		MocapDoaBarrelRoll.init();
	}
}

//?}