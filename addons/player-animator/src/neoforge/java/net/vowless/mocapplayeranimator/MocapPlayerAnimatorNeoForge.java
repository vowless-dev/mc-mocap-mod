package net.vowless.mocapplayeranimator;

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
import net.vowless.mocapplayeranimator.client.ActorAnimations;
import net.vowless.mocapplayeranimator.network.ActorAnimationsPayload;
import net.vowless.mocapplayeranimator.network.AnimationsPayload;

@Mod(MocapPlayerAnimator.MOD_ID)
public class MocapPlayerAnimatorNeoForge
{
	public MocapPlayerAnimatorNeoForge(IEventBus modBus)
	{
		modBus.addListener(MocapPlayerAnimatorNeoForge::registerPayloads);
		NeoForge.EVENT_BUS.addListener((PlayerEvent.StartTracking event) ->
		{
			if (event.getEntity() instanceof ServerPlayer player) { MocapPlayerAnimator.onStartTracking(player, event.getTarget()); }
		});
		NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) ->
		{
			if (event.getEntity() instanceof ServerPlayer player) { MocapPlayerAnimator.onClientReady(player); }
		});
		//? if >=1.21.11 {
		/*if (FMLEnvironment.getDist().isClient()) { MocapPlayerAnimatorNeoForgeClient.init((ModList.get().isLoaded("playeranimator") || ModList.get().isLoaded("player-animator"))); }
		*///?} elif <1.21.11 {
		if (FMLEnvironment.dist.isClient()) { MocapPlayerAnimatorNeoForgeClient.init((ModList.get().isLoaded("playeranimator") || ModList.get().isLoaded("player-animator"))); }
		//?}

		MocapPlayerAnimator.init((player, payload) ->
		{
			if (player.connection.hasChannel(payload.type())) { PacketDistributor.sendToPlayer(player, payload); }
		});
	}

	private static void registerPayloads(RegisterPayloadHandlersEvent event)
	{
		PayloadRegistrar registrar = event.registrar("1").optional(); // allows joining without this mod
		registrar.playToServer(AnimationsPayload.TYPE, AnimationsPayload.CODEC, (payload, ctx) -> MocapPlayerAnimator.onAnimations((ServerPlayer)ctx.player(), payload));
		registrar.playToClient(ActorAnimationsPayload.TYPE, ActorAnimationsPayload.CODEC, (payload, ctx) -> ActorAnimations.onActorAnimations(payload));
	}
}
