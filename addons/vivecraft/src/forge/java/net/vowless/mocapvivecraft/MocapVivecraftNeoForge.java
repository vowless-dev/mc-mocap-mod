//? if <1.20.2 {
/*package net.vowless.mocapvivecraft;

import net.minecraftforge.fml.common.Mod;

@Mod(MocapVivecraft.MOD_ID)
public class MocapVivecraftNeoForge
{
	public MocapVivecraftNeoForge()
	{
		if (!net.minecraftforge.fml.ModList.get().isLoaded("vivecraft")) { return; }
		MocapVivecraft.init();
	}
}

*///?}