package net.vowless.mocapfigura;

import net.minecraft.client.Minecraft;
//? if >=1.20.6 {
import net.neoforged.neoforge.client.event.ClientTickEvent;
//?}
import net.neoforged.neoforge.common.NeoForge;
//? if >=1.20.6 {
import net.neoforged.neoforge.network.PacketDistributor;
//?} elif <1.20.4 {
/*import net.neoforged.neoforge.event.TickEvent;
*///?} elif =1.20.4 {
/*import net.neoforged.neoforge.event.TickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
*///?}
import net.vowless.mocapfigura.client.ActorAvatars;
import net.vowless.mocapfigura.network.ActorAvatarPayload;
import net.vowless.mocapfigura.network.ActorPingPayload;
import net.vowless.mocapfigura.network.PingPayload;

/** Separate class, because servers can't load classes of the client. */
class MocapFiguraNeoForgeClient
{
	static void init()
	{
		//? if >=1.20.6 {
		NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> ActorAvatars.tick(Minecraft.getInstance()));
		//?} elif <1.20.6 {
		/*NeoForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) ->
		{
			if (event.phase == TickEvent.Phase.END) { ActorAvatars.tick(Minecraft.getInstance()); }
		});
		*///?}
		ActorAvatars.init((payload) ->
		{
			//? if >=1.20.6 {
			if (Minecraft.getInstance().getConnection().hasChannel(PingPayload.TYPE)) { PacketDistributor.sendToServer(payload); }
			//?} elif <1.20.4 {
			/*if (MocapFiguraNeoForge.CHANNEL.isRemotePresent(Minecraft.getInstance().getConnection().getConnection())) { MocapFiguraNeoForge.CHANNEL.sendToServer(payload); }
			*///?} elif =1.20.4 {
			/*if (Minecraft.getInstance().getConnection().isConnected(PingPayload.ID)) { PacketDistributor.SERVER.noArg().send(payload); }
			*///?}
		});
	}

	static void onAvatar(ActorAvatarPayload payload)
	{
		ActorAvatars.onAvatar(payload);
	}

	static void onPing(ActorPingPayload payload)
	{
		ActorAvatars.onPing(payload);
	}
}
