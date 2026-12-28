package net.vowless.mocapaccessories;

import net.neoforged.fml.common.Mod;

@Mod(MocapAccessories.MOD_ID)
public class MocapAccessoriesNeoForge
{
	public MocapAccessoriesNeoForge()
	{
		if (!net.neoforged.fml.ModList.get().isLoaded("accessories")) { return; }
		MocapAccessories.init();
	}
}
