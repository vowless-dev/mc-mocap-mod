package net.vowless.mocapplayeranimator;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.vowless.mocapplayeranimator.client.ActorAnimations;
import net.vowless.mocapplayeranimator.client.LocalAnimations;
import net.vowless.mocapplayeranimator.network.ActorAnimationsPayload;
import net.vowless.mocapplayeranimator.network.AnimationsPayload;

public class MocapPlayerAnimatorFabricClient implements ClientModInitializer
{
	@Override public void onInitializeClient()
	{
		//? if >=1.21.1 {
		ClientPlayNetworking.registerGlobalReceiver(ActorAnimationsPayload.TYPE, (payload, ctx) -> ActorAnimations.onActorAnimations(payload));
		//?} elif <1.21.1 {
		/*ClientPlayNetworking.registerGlobalReceiver(ActorAnimationsPayload.ID, (minecraft, handler, buf, sender) ->
		{
			ActorAnimationsPayload payload = new ActorAnimationsPayload(buf);
			minecraft.execute(() -> ActorAnimations.onActorAnimations(payload));
		});
		*///?}
		ClientPlayConnectionEvents.DISCONNECT.register((handler, minecraft) -> ActorAnimations.clear());
		if (!FabricLoader.getInstance().isModLoaded("playeranimator") && !FabricLoader.getInstance().isModLoaded("player-animator")) { return; }

		ClientTickEvents.END_CLIENT_TICK.register(LocalAnimations::tick);
		//? if >=1.21.1 {
		LocalAnimations.init((payload) ->
		{
			if (ClientPlayNetworking.canSend(AnimationsPayload.TYPE)) { ClientPlayNetworking.send(payload); }
		});
		//?} elif <1.21.1 {
		/*LocalAnimations.init(() -> ClientPlayNetworking.canSend(AnimationsPayload.ID));
		*///?}
	}
}
