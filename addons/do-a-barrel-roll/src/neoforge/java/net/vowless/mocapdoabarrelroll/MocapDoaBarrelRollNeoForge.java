package net.vowless.mocapdoabarrelroll;

import net.neoforged.fml.common.Mod;

@Mod(MocapDoaBarrelRoll.MOD_ID)
public class MocapDoaBarrelRollNeoForge
{
	public MocapDoaBarrelRollNeoForge()
	{
		if (!net.neoforged.fml.ModList.get().isLoaded("do_a_barrel_roll")) { return; }
		MocapDoaBarrelRoll.init();
	}
}
