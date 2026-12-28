package net.vowless.mocapbackpack;

import net.neoforged.fml.common.Mod;

@Mod(MocapBackpack.MOD_ID)
public class MocapBackpackNeoForge
{
	public MocapBackpackNeoForge()
	{
		if (!net.neoforged.fml.ModList.get().isLoaded("travelersbackpack")) { return; }
		MocapBackpack.init(new BackpackAccessNeoForge());
	}
}
