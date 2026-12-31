//? if <1.21.1 {
/*package net.vowless.mocapplayeranimator;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.event.EventNetworkChannel;
import net.vowless.mocapplayeranimator.client.ActorAnimations;
import net.vowless.mocapplayeranimator.network.ActorAnimationsPayload;
import net.vowless.mocapplayeranimator.network.AnimationsPayload;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

@Mod(MocapPlayerAnimator.MOD_ID)
public class MocapPlayerAnimatorNeoForge
{
	private static final Map<ResourceLocation, EventNetworkChannel> CHANNELS = new HashMap<>();

	public MocapPlayerAnimatorNeoForge()
	{
		register(AnimationsPayload.ID, NetworkDirection.PLAY_TO_SERVER, AnimationsPayload::new, (payload, player) -> MocapPlayerAnimator.onAnimations(player, payload));
		register(ActorAnimationsPayload.ID, NetworkDirection.PLAY_TO_CLIENT, ActorAnimationsPayload::new, (payload, player) -> ActorAnimations.onActorAnimations(payload));

		MinecraftForge.EVENT_BUS.addListener((PlayerEvent.StartTracking event) ->
		{
			if (event.getEntity() instanceof ServerPlayer player) { MocapPlayerAnimator.onStartTracking(player, event.getTarget()); }
		});
		MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) ->
		{
			if (event.getEntity() instanceof ServerPlayer player) { MocapPlayerAnimator.onClientReady(player); }
		});
		if (FMLEnvironment.dist.isClient()) { MocapPlayerAnimatorNeoForgeClient.init((ModList.get().isLoaded("playeranimator") || ModList.get().isLoaded("player-animator"))); }

		MocapPlayerAnimator.init((player, id) -> CHANNELS.get(id).isRemotePresent(player.connection.connection));
	}

	/^* Every version is accepted, which allows joining without this mod. ^/
	private static <T> void register(ResourceLocation id, NetworkDirection direction, Function<FriendlyByteBuf, T> reader, BiConsumer<T, ServerPlayer> handler)
	{
		EventNetworkChannel channel = NetworkRegistry.newEventChannel(id, () -> "1", (version) -> true, (version) -> true);
		channel.addListener((NetworkEvent event) ->
		{
			NetworkEvent.Context ctx = event.getSource().get();
			if (event.getPayload() == null || ctx.getDirection() != direction) { return; }
			T payload = reader.apply(event.getPayload());
			ctx.enqueueWork(() -> handler.accept(payload, ctx.getSender()));
			ctx.setPacketHandled(true);
		});
		CHANNELS.put(id, channel);
	}

	static boolean isPresent(ResourceLocation id, net.minecraft.network.Connection connection)
	{
		return CHANNELS.get(id).isRemotePresent(connection);
	}
}

*///?}