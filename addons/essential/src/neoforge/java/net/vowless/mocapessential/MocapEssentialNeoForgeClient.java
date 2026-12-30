package net.vowless.mocapessential;

import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
//? if >=1.21.8 {
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
//?} elif <1.21.8 {
/*import net.neoforged.neoforge.network.PacketDistributor;
*///?}
import net.vowless.mocapessential.client.ActorOutfits;
import net.vowless.mocapessential.client.EssentialOutfits;
import net.vowless.mocapessential.network.OutfitPayload;

/** Separate class, because servers can't load classes of the client. */
class MocapEssentialNeoForgeClient
{
	static void init(boolean hasEssential)
	{
		NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> ActorOutfits.clear());
		if (!hasEssential) { return; }

		NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> EssentialOutfits.tick(Minecraft.getInstance()));
		EssentialOutfits.init((payload) ->
		{
			//? if >=1.21.8 {
			if (Minecraft.getInstance().getConnection().hasChannel(OutfitPayload.TYPE)) { ClientPacketDistributor.sendToServer(payload); }
			//?} elif <1.21.8 {
			/*if (Minecraft.getInstance().getConnection().hasChannel(OutfitPayload.TYPE)) { PacketDistributor.sendToServer(payload); }
			*///?}
		});
	}
}
