package net.mt1006.mocapcomp.emotecraft;

import net.minecraftforge.fml.common.Mod;

@Mod(MocapEmotecraftCompMod.MOD_ID)
public class MocapEmotecraftCompModNeoForge
{
	public MocapEmotecraftCompModNeoForge()
	{
		if (!net.minecraftforge.fml.ModList.get().isLoaded("emotecraft")) { return; }
		MocapEmotecraftCompMod.init();
	}
}
