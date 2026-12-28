package net.vowless.mocapbettercombat;

import net.neoforged.fml.common.Mod;

@Mod(MocapBetterCombat.MOD_ID)
public class MocapBetterCombatNeoForge
{
	public MocapBetterCombatNeoForge()
	{
		if (!net.neoforged.fml.ModList.get().isLoaded("bettercombat")) { return; }
		MocapBetterCombat.init();
	}
}
