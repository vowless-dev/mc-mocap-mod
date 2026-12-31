package net.vowless.mocapvivecraft;

import net.neoforged.fml.common.Mod;

@Mod(MocapVivecraft.MOD_ID)
public class MocapVivecraftNeoForge
{
	public MocapVivecraftNeoForge()
	{
		if (!net.neoforged.fml.ModList.get().isLoaded("vivecraft")) { return; }
		MocapVivecraft.init();
	}
}
