package net.vowless.mocapspellengine;

import net.neoforged.fml.common.Mod;

@Mod(MocapSpellEngine.MOD_ID)
public class MocapSpellEngineNeoForge
{
	public MocapSpellEngineNeoForge()
	{
		if (!net.neoforged.fml.ModList.get().isLoaded("spell_engine")) { return; }
		MocapSpellEngine.init();
		net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) -> SpellPlayback.onEndTick());
		net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent event) -> SpellPlayback.onServerStop());
	}
}
