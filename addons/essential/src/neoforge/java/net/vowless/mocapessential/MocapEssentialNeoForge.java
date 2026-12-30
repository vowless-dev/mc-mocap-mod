package net.vowless.mocapessential;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.vowless.mocapessential.client.ActorOutfits;
import net.vowless.mocapessential.network.ActorOutfitPayload;
import net.vowless.mocapessential.network.OutfitPayload;

@Mod(MocapEssential.MOD_ID)
public class MocapEssentialNeoForge
{
	public MocapEssentialNeoForge(IEventBus modBus)
	{
		modBus.addListener(MocapEssentialNeoForge::registerPayloads);
		NeoForge.EVENT_BUS.addListener((PlayerEvent.StartTracking event) ->
		{
			if (event.getEntity() instanceof ServerPlayer player) { MocapEssential.onStartTracking(player, event.getTarget()); }
		});
		NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) ->
		{
			if (event.getEntity() instanceof ServerPlayer player) { MocapEssential.onClientReady(player); }
		});
		//? if >=1.21.11 {
		if (FMLEnvironment.getDist().isClient()) { MocapEssentialNeoForgeClient.init(ModList.get().isLoaded("essential")); }
		//?} elif <1.21.11 {
		/*if (FMLEnvironment.dist.isClient()) { MocapEssentialNeoForgeClient.init(ModList.get().isLoaded("essential")); }
		*///?}

		MocapEssential.init((player, payload) ->
		{
			if (player.connection.hasChannel(payload.type())) { PacketDistributor.sendToPlayer(player, payload); }
		});
	}

	private static void registerPayloads(RegisterPayloadHandlersEvent event)
	{
		PayloadRegistrar registrar = event.registrar("1").optional(); // allows joining without this mod
		registrar.playToServer(OutfitPayload.TYPE, OutfitPayload.CODEC, (payload, ctx) -> MocapEssential.onOutfit((ServerPlayer)ctx.player(), payload));
		registrar.playToClient(ActorOutfitPayload.TYPE, ActorOutfitPayload.CODEC, (payload, ctx) -> ActorOutfits.onActorOutfit(payload));
	}
}
