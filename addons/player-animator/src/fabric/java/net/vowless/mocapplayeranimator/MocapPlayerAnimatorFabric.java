package net.vowless.mocapplayeranimator;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
//? if >=26.1 {
/*import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
*///?} elif <1.21.1 {
/*import net.fabricmc.fabric.api.networking.v1.S2CPlayChannelEvents;
*///?} elif >=1.21.1 && <26.1 {
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.S2CPlayChannelEvents;
//?}
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.vowless.mocapplayeranimator.network.ActorAnimationsPayload;
import net.vowless.mocapplayeranimator.network.AnimationsPayload;

public class MocapPlayerAnimatorFabric implements ModInitializer
{
	@Override public void onInitialize()
	{
		//? if >=26.1 {
		/*PayloadTypeRegistry.clientboundPlay().register(ActorAnimationsPayload.TYPE, ActorAnimationsPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(AnimationsPayload.TYPE, AnimationsPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(AnimationsPayload.TYPE, (payload, ctx) -> MocapPlayerAnimator.onAnimations(ctx.player(), payload));
		*///?} elif <1.21.1 {
		/*ServerPlayNetworking.registerGlobalReceiver(AnimationsPayload.ID, (server, player, handler, buf, sender) ->
		{
			AnimationsPayload payload = new AnimationsPayload(buf);
			server.execute(() -> MocapPlayerAnimator.onAnimations(player, payload));
		});
		*///?} elif >=1.21.1 && <26.1 {
		PayloadTypeRegistry.playS2C().register(ActorAnimationsPayload.TYPE, ActorAnimationsPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(AnimationsPayload.TYPE, AnimationsPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(AnimationsPayload.TYPE, (payload, ctx) -> MocapPlayerAnimator.onAnimations(ctx.player(), payload));
		//?}

		EntityTrackingEvents.START_TRACKING.register((entity, player) -> MocapPlayerAnimator.onStartTracking(player, entity));
		//? if >=26.1 {
		/*ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> server.execute(() -> MocapPlayerAnimator.onClientReady(handler.player)));
		*///?} elif <1.21.1 {
		/*S2CPlayChannelEvents.REGISTER.register((handler, sender, server, channels) ->
		{
			if (channels.contains(ActorAnimationsPayload.ID)) { server.execute(() -> MocapPlayerAnimator.onClientReady(handler.player)); }
		});
		*///?} elif >=1.21.1 && <26.1 {
		S2CPlayChannelEvents.REGISTER.register((handler, sender, server, channels) ->
		{
			if (channels.contains(ActorAnimationsPayload.TYPE.id())) { server.execute(() -> MocapPlayerAnimator.onClientReady(handler.player)); }
		});
		//?}

		//? if >=1.21.1 {
		MocapPlayerAnimator.init((player, payload) ->
		{
			if (ServerPlayNetworking.canSend(player, payload.type())) { ServerPlayNetworking.send(player, payload); }
		});
		//?} elif <1.21.1 {
		/*MocapPlayerAnimator.init(ServerPlayNetworking::canSend);
		*///?}
	}
}
