package net.vowless.mocapfigura;

//? if <1.20.4 {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.server.level.ServerPlayer;
//? if >=1.20.4 {
import net.neoforged.bus.api.IEventBus;
//?}
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
//? if <1.20.4 {
/*import net.neoforged.neoforge.network.NetworkRegistry;
*///?}
import net.neoforged.neoforge.network.PacketDistributor;
//? if >=1.20.6 {
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
//?} elif <1.20.4 {
/*import net.neoforged.neoforge.network.PlayNetworkDirection;
import net.neoforged.neoforge.network.simple.SimpleChannel;
*///?} elif =1.20.4 {
/*import net.neoforged.neoforge.network.event.RegisterPayloadHandlerEvent;
import net.neoforged.neoforge.network.registration.IPayloadRegistrar;
*///?}
import net.vowless.mocapfigura.network.ActorAvatarPayload;
import net.vowless.mocapfigura.network.ActorPingPayload;
import net.vowless.mocapfigura.network.PingPayload;

@Mod(MocapFigura.MOD_ID)
public class MocapFiguraNeoForge
{
	//? if >=1.20.4 {
	public MocapFiguraNeoForge(IEventBus modBus)
	//?} elif <1.20.4 {
	/*static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation(MocapFigura.MOD_ID, "neoforge"),
			() -> "1", (version) -> true, (version) -> true); // allows joining without this mod

	public MocapFiguraNeoForge()
	*///?}
	{
		//? if >=1.20.4 {
		if (!net.neoforged.fml.ModList.get().isLoaded("figura")) { return; }
		modBus.addListener(MocapFiguraNeoForge::registerPayloads);
		//?} elif <1.20.4 {
		/*boolean hasFigura = FMLEnvironment.dist.isClient() && ModList.get().isLoaded("figura");
		CHANNEL.messageBuilder(PingPayload.class, 0, PlayNetworkDirection.PLAY_TO_SERVER)
				.encoder(PingPayload::write).decoder(PingPayload::new)
				.consumerMainThread((payload, ctx) -> MocapFigura.onPing(ctx.getSender(), payload)).add();
		CHANNEL.messageBuilder(ActorAvatarPayload.class, 1, PlayNetworkDirection.PLAY_TO_CLIENT)
				.encoder(ActorAvatarPayload::write).decoder(ActorAvatarPayload::new)
				.consumerMainThread((payload, ctx) ->
				{
					if (hasFigura) { MocapFiguraNeoForgeClient.onAvatar(payload); }
				}).add();
		CHANNEL.messageBuilder(ActorPingPayload.class, 2, PlayNetworkDirection.PLAY_TO_CLIENT)
				.encoder(ActorPingPayload::write).decoder(ActorPingPayload::new)
				.consumerMainThread((payload, ctx) ->
				{
					if (hasFigura) { MocapFiguraNeoForgeClient.onPing(payload); }
				}).add();

		*///?}
		NeoForge.EVENT_BUS.addListener((PlayerEvent.StartTracking event) ->
		{
			if (event.getEntity() instanceof ServerPlayer player) { MocapFigura.onStartTracking(player, event.getTarget()); }
		});
		//? if >=1.20.4 {
		if (FMLEnvironment.dist.isClient() && ModList.get().isLoaded("figura")) { MocapFiguraNeoForgeClient.init(); }
		//?} elif <1.20.4 {
		/*if (hasFigura) { MocapFiguraNeoForgeClient.init(); }
		*///?}
		MocapFigura.init((player, payload) ->
		{
			//? if >=1.20.6 {
			if (player.connection.hasChannel(payload.type())) { PacketDistributor.sendToPlayer(player, payload); }
			//?} elif <1.20.4 {
			/*if (CHANNEL.isRemotePresent(player.connection.connection)) { CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), payload); }
			*///?} elif =1.20.4 {
			/*if (player.connection.isConnected(payload.id())) { PacketDistributor.PLAYER.with(player).send(payload); }
			*///?}
		});
	//? if >=1.20.6 {
	}

	private static void registerPayloads(RegisterPayloadHandlersEvent event)
	{
		PayloadRegistrar registrar = event.registrar("1").optional(); // allows joining without this mod
		registrar.playToServer(PingPayload.TYPE, PingPayload.CODEC, (payload, ctx) -> MocapFigura.onPing((ServerPlayer)ctx.player(), payload));

		// clients without Figura don't receive anything
		if (FMLEnvironment.dist.isClient() && !ModList.get().isLoaded("figura")) { return; }
		registrar.playToClient(ActorAvatarPayload.TYPE, ActorAvatarPayload.CODEC, (payload, ctx) -> MocapFiguraNeoForgeClient.onAvatar(payload));
		registrar.playToClient(ActorPingPayload.TYPE, ActorPingPayload.CODEC, (payload, ctx) -> MocapFiguraNeoForgeClient.onPing(payload));
	//?} elif =1.20.4 {
	/*}

	private static void registerPayloads(RegisterPayloadHandlerEvent event)
	{
		IPayloadRegistrar registrar = event.registrar(MocapFigura.MOD_ID).versioned("1").optional(); // allows joining without this mod
		registrar.play(PingPayload.ID, PingPayload::new, (handler) -> handler.server((payload, ctx) ->
				ctx.workHandler().execute(() -> ctx.player().ifPresent((player) -> MocapFigura.onPing((ServerPlayer)player, payload)))));

		// clients without Figura don't receive anything
		if (FMLEnvironment.dist.isClient() && !ModList.get().isLoaded("figura")) { return; }
		registrar.play(ActorAvatarPayload.ID, ActorAvatarPayload::new, (handler) -> handler.client((payload, ctx) ->
				ctx.workHandler().execute(() -> MocapFiguraNeoForgeClient.onAvatar(payload))));
		registrar.play(ActorPingPayload.ID, ActorPingPayload::new, (handler) -> handler.client((payload, ctx) ->
				ctx.workHandler().execute(() -> MocapFiguraNeoForgeClient.onPing(payload))));
	*///?}
	}
}
