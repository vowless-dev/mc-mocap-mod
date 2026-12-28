package net.vowless.mocapcpm;

import net.neoforged.fml.common.Mod;

@Mod(MocapCpm.MOD_ID)
public class MocapCpmNeoForge
{
	public MocapCpmNeoForge()
	{
		if (!net.neoforged.fml.ModList.get().isLoaded("cpm")) { return; }
		MocapCpm.init();
	}
}
