package net.vowless.mocapvisor;

import net.neoforged.fml.common.Mod;

@Mod(MocapVisor.MOD_ID)
public class MocapVisorNeoForge
{
	public MocapVisorNeoForge()
	{
		if (!net.neoforged.fml.ModList.get().isLoaded("visor")) { return; }
		MocapVisor.init();
	}
}
