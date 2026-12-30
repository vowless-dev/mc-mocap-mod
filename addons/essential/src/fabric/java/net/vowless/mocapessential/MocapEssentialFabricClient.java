package net.vowless.mocapessential;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.vowless.mocapessential.client.ActorOutfits;
import net.vowless.mocapessential.client.EssentialOutfits;
import net.vowless.mocapessential.network.ActorOutfitPayload;
import net.vowless.mocapessential.network.OutfitPayload;

public class MocapEssentialFabricClient implements ClientModInitializer
{
	@Override public void onInitializeClient()
	{
		//? if >=1.21.1 {
		ClientPlayNetworking.registerGlobalReceiver(ActorOutfitPayload.TYPE, (payload, ctx) -> ActorOutfits.onActorOutfit(payload));
		//?} elif <1.21.1 {
		/*ClientPlayNetworking.registerGlobalReceiver(ActorOutfitPayload.ID, (minecraft, handler, buf, sender) ->
		{
			ActorOutfitPayload payload = new ActorOutfitPayload(buf);
			minecraft.execute(() -> ActorOutfits.onActorOutfit(payload));
		});
		*///?}
		ClientPlayConnectionEvents.DISCONNECT.register((handler, minecraft) -> ActorOutfits.clear());
		if (!FabricLoader.getInstance().isModLoaded("essential")) { return; }

		ClientTickEvents.END_CLIENT_TICK.register(EssentialOutfits::tick);
		//? if >=1.21.1 {
		EssentialOutfits.init((payload) ->
		{
			if (ClientPlayNetworking.canSend(OutfitPayload.TYPE)) { ClientPlayNetworking.send(payload); }
		});
		//?} elif <1.21.1 {
		/*EssentialOutfits.init(() -> ClientPlayNetworking.canSend(OutfitPayload.ID));
		*///?}
	}
}
