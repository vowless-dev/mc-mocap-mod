//? if <1.21.1 {
/*package net.vowless.mocapessential;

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
import net.vowless.mocapessential.client.ActorOutfits;
import net.vowless.mocapessential.network.ActorOutfitPayload;
import net.vowless.mocapessential.network.OutfitPayload;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

@Mod(MocapEssential.MOD_ID)
public class MocapEssentialNeoForge
{
	private static final Map<ResourceLocation, EventNetworkChannel> CHANNELS = new HashMap<>();

	public MocapEssentialNeoForge()
	{
		register(OutfitPayload.ID, NetworkDirection.PLAY_TO_SERVER, OutfitPayload::new, (payload, player) -> MocapEssential.onOutfit(player, payload));
		register(ActorOutfitPayload.ID, NetworkDirection.PLAY_TO_CLIENT, ActorOutfitPayload::new, (payload, player) -> ActorOutfits.onActorOutfit(payload));

		MinecraftForge.EVENT_BUS.addListener((PlayerEvent.StartTracking event) ->
		{
			if (event.getEntity() instanceof ServerPlayer player) { MocapEssential.onStartTracking(player, event.getTarget()); }
		});
		MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) ->
		{
			if (event.getEntity() instanceof ServerPlayer player) { MocapEssential.onClientReady(player); }
		});
		if (FMLEnvironment.dist.isClient()) { MocapEssentialNeoForgeClient.init(ModList.get().isLoaded("essential")); }

		MocapEssential.init((player, id) -> CHANNELS.get(id).isRemotePresent(player.connection.connection));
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