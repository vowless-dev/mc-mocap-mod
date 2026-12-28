package net.vowless.mocapvs;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.ResourceLocation;

public class MocapVSFabric implements ModInitializer
{
	private static final ResourceLocation AFTER_MOCAP = new ResourceLocation(MocapVS.MOD_ID, "after_mocap");

	@Override public void onInitialize()
	{
		if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("valkyrienskies")) { return; }
		MocapVS.init();
		ServerTickEvents.END_SERVER_TICK.addPhaseOrdering(Event.DEFAULT_PHASE, AFTER_MOCAP);
		ServerTickEvents.END_SERVER_TICK.register(AFTER_MOCAP, (server) -> ShipPlayback.onEndTick());
		ServerLifecycleEvents.SERVER_STOPPED.register((server) -> ShipPlayback.onServerStop());
	}
}
