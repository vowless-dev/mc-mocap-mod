//? if <1.20.4 {
/*package net.vowless.mocapcarryon;

import net.minecraftforge.fml.common.Mod;

@Mod(MocapCarryOn.MOD_ID)
public class MocapCarryOnNeoForge
{
	public MocapCarryOnNeoForge()
	{
		if (!net.minecraftforge.fml.ModList.get().isLoaded("carryon")) { return; }
		MocapCarryOn.init();
	}
}

*///?}