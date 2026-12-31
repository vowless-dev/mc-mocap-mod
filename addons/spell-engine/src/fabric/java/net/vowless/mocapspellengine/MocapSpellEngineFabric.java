package net.vowless.mocapspellengine;

import net.fabricmc.api.ModInitializer;

public class MocapSpellEngineFabric implements ModInitializer
{
	@Override public void onInitialize()
	{
		if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("spell_engine")) { return; }
		MocapSpellEngine.init();
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register((server) -> SpellPlayback.onEndTick());
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED.register((server) -> SpellPlayback.onServerStop());
	}
}
