//? if >=1.21.1 {
/*package net.vowless.mocapessential;

import net.minecraft.client.Minecraft;
import net.minecraft.network.Connection;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.vowless.mocapessential.client.ActorOutfits;
import net.vowless.mocapessential.client.EssentialOutfits;

/^* Separate class, because servers can't load classes of the client. ^/
class MocapEssentialForgeClient
{
	static void init(boolean hasEssential)
	{
		MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> ActorOutfits.clear());
		ActorOutfits.testSender = (payload) -> MocapEssentialForge.CHANNEL.send(payload, Minecraft.getInstance().getConnection().getConnection());
		if (!hasEssential) { return; }

		MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) ->
		{
			if (event.phase == TickEvent.Phase.END) { EssentialOutfits.tick(Minecraft.getInstance()); }
		});
		EssentialOutfits.init((payload) ->
		{
			Connection connection = Minecraft.getInstance().getConnection().getConnection();
			if (MocapEssentialForge.CHANNEL.isRemotePresent(connection)) { MocapEssentialForge.CHANNEL.send(payload, connection); }
		});
	}
}

*///?}