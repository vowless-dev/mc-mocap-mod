//? if <1.20.2 {
/*package net.vowless.mocapvisor;

import net.minecraftforge.fml.common.Mod;

@Mod(MocapVisor.MOD_ID)
public class MocapVisorNeoForge
{
	public MocapVisorNeoForge()
	{
		if (!net.minecraftforge.fml.ModList.get().isLoaded("visor")) { return; }
		MocapVisor.init();
	}
}

*///?}