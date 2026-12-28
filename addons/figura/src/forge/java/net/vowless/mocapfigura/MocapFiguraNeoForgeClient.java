//? if <1.20.2 {
/*package net.vowless.mocapfigura;

import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.vowless.mocapfigura.client.ActorAvatars;
import net.vowless.mocapfigura.network.ActorAvatarPayload;
import net.vowless.mocapfigura.network.ActorPingPayload;
import net.vowless.mocapfigura.network.PingPayload;

/^* Separate class, because servers can't load classes of the client. ^/
class MocapFiguraNeoForgeClient
{
	static void init()
	{
		MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) ->
		{
			if (event.phase == TickEvent.Phase.END) { ActorAvatars.tick(Minecraft.getInstance()); }
		});
		ActorAvatars.init(() -> MocapFiguraNeoForge.isPresent(PingPayload.ID, Minecraft.getInstance().getConnection().getConnection()));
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

*///?}