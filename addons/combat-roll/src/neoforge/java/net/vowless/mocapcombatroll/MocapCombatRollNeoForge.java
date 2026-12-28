package net.vowless.mocapcombatroll;

import net.neoforged.fml.common.Mod;

@Mod(MocapCombatRoll.MOD_ID)
public class MocapCombatRollNeoForge
{
	public MocapCombatRollNeoForge()
	{
		//? if >=1.21.1 {
		if (!net.neoforged.fml.ModList.get().isLoaded("combat_roll")) { return; }
		//?} elif <1.21.1 {
		/*if (!net.neoforged.fml.ModList.get().isLoaded("combatroll")) { return; }
		*///?}
		MocapCombatRoll.init();
	}
}
