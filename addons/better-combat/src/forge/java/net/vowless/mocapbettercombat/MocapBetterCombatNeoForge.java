//? if <1.20.2 {
/*package net.vowless.mocapbettercombat;

import net.minecraftforge.fml.common.Mod;

@Mod(MocapBetterCombat.MOD_ID)
public class MocapBetterCombatNeoForge
{
	public MocapBetterCombatNeoForge()
	{
		if (!net.minecraftforge.fml.ModList.get().isLoaded("bettercombat")) { return; }
		MocapBetterCombat.init();
	}
}

*///?}