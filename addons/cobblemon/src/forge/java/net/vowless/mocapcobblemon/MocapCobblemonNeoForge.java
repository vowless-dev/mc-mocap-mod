//? if <1.20.2 {
/*package net.vowless.mocapcobblemon;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.fml.common.Mod;

@Mod(MocapCobblemon.MOD_ID)
public class MocapCobblemonNeoForge
{
	public MocapCobblemonNeoForge()
	{
		if (!net.minecraftforge.fml.ModList.get().isLoaded("cobblemon")) { return; }
		MinecraftForge.EVENT_BUS.addListener((EntityJoinLevelEvent event) -> MocapCobblemon.onEntityLoad(event.getEntity()));
	}
}

*///?}
