package net.vowless.mocapcarryon;

import net.neoforged.fml.common.Mod;

@Mod(MocapCarryOn.MOD_ID)
public class MocapCarryOnNeoForge
{
	public MocapCarryOnNeoForge()
	{
		if (!net.neoforged.fml.ModList.get().isLoaded("carryon")) { return; }
		MocapCarryOn.init();
	}
}
