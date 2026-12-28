//? if >=1.20.2 {
package net.vowless.mocapfigura;

import net.minecraft.client.Minecraft;
import net.minecraft.network.Connection;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.vowless.mocapfigura.client.ActorAvatars;
import net.vowless.mocapfigura.network.ActorAvatarPayload;
import net.vowless.mocapfigura.network.ActorPingPayload;

/** Separate class, because servers can't load classes of the client. */
class MocapFiguraForgeClient
{
	static void init()
	{
		MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) ->
		{
			if (event.phase == TickEvent.Phase.END) { ActorAvatars.tick(Minecraft.getInstance()); }
		});
		ActorAvatars.init((payload) ->
		{
			Connection connection = Minecraft.getInstance().getConnection().getConnection();
			if (MocapFiguraForge.CHANNEL.isRemotePresent(connection)) { MocapFiguraForge.CHANNEL.send(payload, connection); }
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

//?}