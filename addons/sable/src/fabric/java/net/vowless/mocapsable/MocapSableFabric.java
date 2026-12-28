package net.vowless.mocapsable;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.ResourceLocation;

public class MocapSableFabric implements ModInitializer
{
	private static final ResourceLocation AFTER_MOCAP = ResourceLocation.fromNamespaceAndPath(MocapSable.MOD_ID, "after_mocap");

	@Override public void onInitialize()
	{
		if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("sable")) { return; }
		MocapSable.init();
		ServerTickEvents.END_SERVER_TICK.addPhaseOrdering(Event.DEFAULT_PHASE, AFTER_MOCAP);
		ServerTickEvents.END_SERVER_TICK.register(AFTER_MOCAP, (server) -> StructurePlayback.onEndTick());
		ServerLifecycleEvents.SERVER_STOPPED.register((server) -> StructurePlayback.onServerStop());
	}
}
