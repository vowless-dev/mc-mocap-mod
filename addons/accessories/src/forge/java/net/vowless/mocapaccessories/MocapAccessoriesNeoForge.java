package net.vowless.mocapaccessories;

import net.minecraftforge.fml.common.Mod;

@Mod(MocapAccessories.MOD_ID)
public class MocapAccessoriesNeoForge
{
	public MocapAccessoriesNeoForge()
	{
		if (!net.minecraftforge.fml.ModList.get().isLoaded("accessories")) { return; }
		MocapAccessories.init();
	}
}
