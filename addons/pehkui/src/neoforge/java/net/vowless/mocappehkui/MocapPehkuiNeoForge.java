package net.vowless.mocappehkui;

import net.neoforged.fml.common.Mod;

@Mod(MocapPehkui.MOD_ID)
public class MocapPehkuiNeoForge
{
	public MocapPehkuiNeoForge()
	{
		if (!net.neoforged.fml.ModList.get().isLoaded("pehkui")) { return; }
		MocapPehkui.init();
	}
}
