package net.vowless.mocaptrinkets;

import net.neoforged.fml.common.Mod;

@Mod(MocapTrinkets.MOD_ID)
public class MocapTrinketsNeoForge
{
	public MocapTrinketsNeoForge()
	{
		if (!net.neoforged.fml.ModList.get().isLoaded("trinkets_updated")) { return; }
		MocapTrinkets.init();
	}
}
