package net.vowless.mocapfigura;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
//? if >=1.20.6 {
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
//?} elif >=1.20.2 && <1.20.6 {
/*import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
*///?}
import net.fabricmc.fabric.api.networking.v1.S2CPlayChannelEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
//? if >=1.20.2 && <1.20.6 {
/*import net.minecraft.network.FriendlyByteBuf;
*///?}
import net.vowless.mocapfigura.network.ActorAvatarPayload;
//? if >=1.20.6 {
import net.vowless.mocapfigura.network.ActorPingPayload;
//?}
import net.vowless.mocapfigura.network.PingPayload;

public class MocapFiguraFabric implements ModInitializer
{
	@Override public void onInitialize()
	{
		if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("figura")) { return; }
		//? if >=1.20.6 {
		PayloadTypeRegistry.playS2C().register(ActorAvatarPayload.TYPE, ActorAvatarPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(ActorPingPayload.TYPE, ActorPingPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(PingPayload.TYPE, PingPayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(PingPayload.TYPE, (payload, ctx) -> MocapFigura.onPing(ctx.player(), payload));
		//?} elif <1.20.6 {
		/*ServerPlayNetworking.registerGlobalReceiver(PingPayload.ID, (server, player, handler, buf, sender) ->
		{
			PingPayload payload = new PingPayload(buf);
			server.execute(() -> MocapFigura.onPing(player, payload));
		});
		*///?}
		EntityTrackingEvents.START_TRACKING.register((entity, player) -> MocapFigura.onStartTracking(player, entity));
		S2CPlayChannelEvents.REGISTER.register((handler, sender, server, channels) ->
		{
			//? if >=1.20.6 {
			if (channels.contains(ActorAvatarPayload.TYPE.id())) { server.execute(() -> MocapFigura.onClientReady(handler.player)); }
			//?} elif <1.20.6 {
			/*if (channels.contains(ActorAvatarPayload.ID)) { server.execute(() -> MocapFigura.onClientReady(handler.player)); }
			*///?}
		});
		//? if >=1.20.6 {
		MocapFigura.init((player, payload) ->
		{
			if (ServerPlayNetworking.canSend(player, payload.type())) { ServerPlayNetworking.send(player, payload); }
		});
		//?} elif <1.20.2 {
		/*MocapFigura.init(ServerPlayNetworking::canSend);
		*///?} elif >=1.20.2 && <1.20.6 {
		/*MocapFigura.init((player, payload) ->
		{
			if (!ServerPlayNetworking.canSend(player, payload.id())) { return; }
			FriendlyByteBuf buf = PacketByteBufs.create();
			payload.write(buf);
			ServerPlayNetworking.send(player, payload.id(), buf);
		});
		*///?}
	}
}
