package net.vowless.mocapcobblemon;

import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

@Mod(MocapCobblemon.MOD_ID)
public class MocapCobblemonNeoForge
{
	public MocapCobblemonNeoForge()
	{
		if (!net.neoforged.fml.ModList.get().isLoaded("cobblemon")) { return; }
		NeoForge.EVENT_BUS.addListener((EntityJoinLevelEvent event) -> MocapCobblemon.onEntityLoad(event.getEntity()));
	}
}
