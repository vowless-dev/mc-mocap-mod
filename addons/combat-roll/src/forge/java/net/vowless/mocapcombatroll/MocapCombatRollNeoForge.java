//? if <1.20.2 {
/*package net.vowless.mocapcombatroll;

import net.minecraftforge.fml.common.Mod;

@Mod(MocapCombatRoll.MOD_ID)
public class MocapCombatRollNeoForge
{
	public MocapCombatRollNeoForge()
	{
		if (!net.minecraftforge.fml.ModList.get().isLoaded("combatroll")) { return; }
		MocapCombatRoll.init();
	}
}

*///?}