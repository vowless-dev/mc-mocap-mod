//? if <1.20.2 {
/*package net.vowless.mocapbackpack;

import net.minecraftforge.fml.common.Mod;

@Mod(MocapBackpack.MOD_ID)
public class MocapBackpackNeoForge
{
	public MocapBackpackNeoForge()
	{
		if (!net.minecraftforge.fml.ModList.get().isLoaded("travelersbackpack")) { return; }
		MocapBackpack.init(new BackpackAccessNeoForge());
	}
}

*///?}