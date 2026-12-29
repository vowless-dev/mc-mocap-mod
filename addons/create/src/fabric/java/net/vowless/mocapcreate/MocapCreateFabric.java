//? if <1.21.1 || >=1.21.11 {
package net.vowless.mocapcreate;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} elif <1.21.1 {
/*import net.minecraft.resources.ResourceLocation;
*///?}

public class MocapCreateFabric implements ModInitializer
{
	//? if >=1.21.11 {
	private static final Identifier AFTER_MOCAP = Identifier.fromNamespaceAndPath(MocapCreate.MOD_ID, "after_mocap");
	//?} elif <1.21.1 {
	/*private static final ResourceLocation AFTER_MOCAP = new ResourceLocation(MocapCreate.MOD_ID, "after_mocap");
	*///?}

	@Override public void onInitialize()
	{
		if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("create")) { return; }
		MocapCreate.init();
		//? if >=1.21.11 {
		net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.playC2S().register(StandingPayload.TYPE, StandingPayload.CODEC);
		net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.registerGlobalReceiver(StandingPayload.TYPE, (payload, context) ->
				ReportedPosition.report(context.player(), payload.entityId(), new net.minecraft.world.phys.Vec3(payload.x(), payload.y(), payload.z())));
		net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> ReportedPosition.forget(handler.player));
		//?}
		ServerTickEvents.END_SERVER_TICK.addPhaseOrdering(Event.DEFAULT_PHASE, AFTER_MOCAP);
		ServerTickEvents.END_SERVER_TICK.register(AFTER_MOCAP, (server) -> ContraptionPlayback.onEndTick());
		ServerLifecycleEvents.SERVER_STOPPED.register((server) -> ContraptionPlayback.onServerStop());
	}
}

//?}