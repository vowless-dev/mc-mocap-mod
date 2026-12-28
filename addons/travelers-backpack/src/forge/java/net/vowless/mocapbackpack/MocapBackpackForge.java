//? if >=1.20.2 {
/*package net.vowless.mocapbackpack;

import net.minecraftforge.fml.common.Mod;

@Mod(MocapBackpack.MOD_ID)
public class MocapBackpackForge
{
	public MocapBackpackForge()
	{
		if (!net.minecraftforge.fml.ModList.get().isLoaded("travelersbackpack")) { return; }
		MocapBackpack.init(new BackpackAccessForge());
	}
}

*///?}