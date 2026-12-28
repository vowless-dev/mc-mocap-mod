//? if <1.20.2 {
/*package net.vowless.mocapcpm;

import net.minecraftforge.fml.common.Mod;

@Mod(MocapCpm.MOD_ID)
public class MocapCpmNeoForge
{
	public MocapCpmNeoForge()
	{
		if (!net.minecraftforge.fml.ModList.get().isLoaded("cpm")) { return; }
		MocapCpm.init();
	}
}

*///?}