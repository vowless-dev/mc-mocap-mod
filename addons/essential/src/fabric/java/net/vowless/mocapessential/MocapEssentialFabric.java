package net.vowless.mocapessential;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
//? if >=26.1 {
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
//?} elif <1.21.1 {
/*import net.fabricmc.fabric.api.networking.v1.S2CPlayChannelEvents;
*///?} elif >=1.21.1 && <26.1 {
/*import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.S2CPlayChannelEvents;
*///?}
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.vowless.mocapessential.network.ActorOutfitPayload;
import net.vowless.mocapessential.network.OutfitPayload;

public class MocapEssentialFabric implements ModInitializer
{
	@Override public void onInitialize()
	{
		//? if >=26.1 {
		PayloadTypeRegistry.clientboundPlay().register(ActorOutfitPayload.TYPE, ActorOutfitPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(OutfitPayload.TYPE, OutfitPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(OutfitPayload.TYPE, (payload, ctx) -> MocapEssential.onOutfit(ctx.player(), payload));
		//?} elif <1.21.1 {
		/*ServerPlayNetworking.registerGlobalReceiver(OutfitPayload.ID, (server, player, handler, buf, sender) ->
		{
			OutfitPayload payload = new OutfitPayload(buf);
			server.execute(() -> MocapEssential.onOutfit(player, payload));
		});
		*///?} elif >=1.21.1 && <26.1 {
		/*PayloadTypeRegistry.playS2C().register(ActorOutfitPayload.TYPE, ActorOutfitPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(OutfitPayload.TYPE, OutfitPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(OutfitPayload.TYPE, (payload, ctx) -> MocapEssential.onOutfit(ctx.player(), payload));
		*///?}

		EntityTrackingEvents.START_TRACKING.register((entity, player) -> MocapEssential.onStartTracking(player, entity));
		//? if >=26.1 {
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> server.execute(() -> MocapEssential.onClientReady(handler.player)));
		//?} elif <1.21.1 {
		/*S2CPlayChannelEvents.REGISTER.register((handler, sender, server, channels) ->
		{
			if (channels.contains(ActorOutfitPayload.ID)) { server.execute(() -> MocapEssential.onClientReady(handler.player)); }
		});
		*///?} elif >=1.21.1 && <26.1 {
		/*S2CPlayChannelEvents.REGISTER.register((handler, sender, server, channels) ->
		{
			if (channels.contains(ActorOutfitPayload.TYPE.id())) { server.execute(() -> MocapEssential.onClientReady(handler.player)); }
		});
		*///?}

		//? if >=1.21.1 {
		MocapEssential.init((player, payload) ->
		{
			if (ServerPlayNetworking.canSend(player, payload.type())) { ServerPlayNetworking.send(player, payload); }
		});
		//?} elif <1.21.1 {
		/*MocapEssential.init(ServerPlayNetworking::canSend);
		*///?}
	}
}
