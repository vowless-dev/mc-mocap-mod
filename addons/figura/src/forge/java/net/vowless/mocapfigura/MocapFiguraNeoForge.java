//? if <1.20.2 {
/*package net.vowless.mocapfigura;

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
import net.vowless.mocapfigura.network.ActorAvatarPayload;
import net.vowless.mocapfigura.network.ActorPingPayload;
import net.vowless.mocapfigura.network.PingPayload;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

@Mod(MocapFigura.MOD_ID)
public class MocapFiguraNeoForge
{
	private static final Map<ResourceLocation, EventNetworkChannel> CHANNELS = new HashMap<>();

	public MocapFiguraNeoForge()
	{
		boolean hasFigura = FMLEnvironment.dist.isClient() && ModList.get().isLoaded("figura");
		register(PingPayload.ID, NetworkDirection.PLAY_TO_SERVER, PingPayload::new, (payload, player) -> MocapFigura.onPing(player, payload));
		register(ActorAvatarPayload.ID, NetworkDirection.PLAY_TO_CLIENT, ActorAvatarPayload::new, (payload, player) ->
		{
			if (hasFigura) { MocapFiguraNeoForgeClient.onAvatar(payload); }
		});
		register(ActorPingPayload.ID, NetworkDirection.PLAY_TO_CLIENT, ActorPingPayload::new, (payload, player) ->
		{
			if (hasFigura) { MocapFiguraNeoForgeClient.onPing(payload); }
		});

		MinecraftForge.EVENT_BUS.addListener((PlayerEvent.StartTracking event) ->
		{
			if (event.getEntity() instanceof ServerPlayer player) { MocapFigura.onStartTracking(player, event.getTarget()); }
		});
		if (hasFigura) { MocapFiguraNeoForgeClient.init(); }
		MocapFigura.init((player, id) -> CHANNELS.get(id).isRemotePresent(player.connection.connection));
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