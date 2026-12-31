//? if <1.20.2 {
/*package net.vowless.mocapspellengine;

import net.minecraftforge.fml.common.Mod;

@Mod(MocapSpellEngine.MOD_ID)
public class MocapSpellEngineNeoForge
{
	public MocapSpellEngineNeoForge()
	{
		if (!net.minecraftforge.fml.ModList.get().isLoaded("spell_engine")) { return; }
		MocapSpellEngine.init();
		net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.TickEvent.ServerTickEvent event) -> { if (event.phase == net.minecraftforge.event.TickEvent.Phase.END) { SpellPlayback.onEndTick(); } });
		net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.server.ServerStoppedEvent event) -> SpellPlayback.onServerStop());
	}
}

*///?}