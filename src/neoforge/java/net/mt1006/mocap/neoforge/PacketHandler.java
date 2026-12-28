package net.mt1006.mocap.neoforge;

//? if <1.20.4 {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.server.level.ServerPlayer;
//? if >=1.20.4 {
import net.minecraft.world.entity.player.Player;
//?}
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.network.MocapPacketC2S;
import net.mt1006.mocap.network.MocapPacketS2C;
//? if >=1.21.8 {
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
//?} elif <1.20.4 {
/*import net.neoforged.neoforge.network.NetworkRegistry;
*///?} elif =1.20.4 {
/*import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
*///?} elif >=1.20.6 && <1.21.8 {
/*import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
*///?}
import net.neoforged.neoforge.network.PacketDistributor;
//? if >=1.20.6 {
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
//?} elif <1.20.4 {
/*import net.neoforged.neoforge.network.PlayNetworkDirection;
import net.neoforged.neoforge.network.simple.SimpleChannel;
*///?} elif =1.20.4 {
/*import net.neoforged.neoforge.network.event.RegisterPayloadHandlerEvent;
import net.neoforged.neoforge.network.handling.PlayPayloadContext;
import net.neoforged.neoforge.network.registration.IPayloadRegistrar;
*///?}
import org.jetbrains.annotations.Nullable;

//? if >=1.21.1 {
@EventBusSubscriber(modid = MocapMod.MOD_ID)
//?} elif =1.20.4 {
/*@Mod.EventBusSubscriber(modid = MocapMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
*///?} elif =1.20.6 {
/*@EventBusSubscriber(modid = MocapMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
*///?}
public class PacketHandler
{
	//? if >=1.20.6 {
	@SubscribeEvent
	public static void register(RegisterPayloadHandlersEvent event)
	//?} elif <1.20.4 {
	/*private static final String VERSION = "1";
	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation(MocapMod.MOD_ID, "neoforge"),
			() -> VERSION, (version) -> true, (version) -> true); // allows joining without this mod

	public static void register()
	*///?} elif =1.20.4 {
	/*@SubscribeEvent
	public static void register(RegisterPayloadHandlerEvent event)
	*///?}
	{
		//? if >=1.20.6 {
		PayloadRegistrar registrar = event.registrar("1").optional(); // allows joining without this mod
		registrar.playToServer(MocapPacketC2S.TYPE, MocapPacketC2S.CODEC, PacketHandler::serverReceiver);
		registrar.playToClient(MocapPacketS2C.TYPE, MocapPacketS2C.CODEC, PacketHandler::clientReceiver);
		//?} elif <1.20.4 {
		/*CHANNEL.messageBuilder(MocapPacketC2S.class, 0, PlayNetworkDirection.PLAY_TO_SERVER)
				.encoder(MocapPacketC2S::write).decoder(MocapPacketC2S::new)
				.consumerMainThread((packet, ctx) -> packet.handle(new Client(ctx.getSender()))).add();
		CHANNEL.messageBuilder(MocapPacketS2C.class, 1, PlayNetworkDirection.PLAY_TO_CLIENT)
				.encoder(MocapPacketS2C::write).decoder(MocapPacketS2C::new)
				.consumerMainThread((packet, ctx) -> packet.handle(new Server())).add();
		*///?} elif =1.20.4 {
		/*IPayloadRegistrar registrar = event.registrar(MocapMod.MOD_ID).versioned("1").optional(); // allows joining without this mod
		registrar.play(MocapPacketC2S.ID, MocapPacketC2S::new, (handler) -> handler.server(PacketHandler::serverReceiver));
		registrar.play(MocapPacketS2C.ID, MocapPacketS2C::new, (handler) -> handler.client(PacketHandler::clientReceiver));
		*///?}
	}

	//? if >=1.20.6 {
	private static void serverReceiver(MocapPacketC2S packet, IPayloadContext ctx)
	//?} elif <1.20.4 {
	/*public static void sendToClient(ServerPlayer player, MocapPacketS2C packet)
	*///?} elif =1.20.4 {
	/*private static void serverReceiver(MocapPacketC2S packet, PlayPayloadContext ctx)
	*///?}
	{
		//? if >=1.20.6 {
		packet.handle(new Client(ctx));
	}

	private static void clientReceiver(MocapPacketS2C packet, IPayloadContext ctx)
	{
		packet.handle(new Server());
		//?} elif <1.20.4 {
		/*CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
		*///?} elif =1.20.4 {
		/*ctx.workHandler().execute(() -> packet.handle(new Client(ctx)));
	}

	private static void clientReceiver(MocapPacketS2C packet, PlayPayloadContext ctx)
	{
		ctx.workHandler().execute(() -> packet.handle(new Server()));
		*///?}
	}

	public static class Client implements MocapPacketC2S.Client
	{
		private final @Nullable ServerPlayer player;

		public Client(@Nullable ServerPlayer player)
		{
			this.player = player;
		}

		//? if >=1.20.6 {
		public Client(IPayloadContext ctx)
		{
			Player player = ctx.player();
			this.player = (player instanceof ServerPlayer) ? (ServerPlayer)player : null;
		}

		//?} elif =1.20.4 {
		/*public Client(PlayPayloadContext ctx)
		{
			Player player = ctx.player().orElse(null);
			this.player = (player instanceof ServerPlayer) ? (ServerPlayer)player : null;
		}

		*///?}
		@Override public @Nullable ServerPlayer getPlayer()
		{
			return player;
		}

		@Override public void respond(MocapPacketS2C packet)
		{
			//? if >=1.20.6 {
			if (player == null || !player.connection.hasChannel(MocapPacketS2C.TYPE)) { return; }
			PacketDistributor.sendToPlayer(player, packet);
			//?} elif <1.20.4 {
			/*if (player == null || !CHANNEL.isRemotePresent(player.connection.connection)) { return; }
			sendToClient(player, packet);
			*///?} elif =1.20.4 {
			/*if (player == null || !player.connection.isConnected(MocapPacketS2C.ID)) { return; }
			PacketDistributor.PLAYER.with(player).send(packet);
			*///?}
		}
	}

	public static class Server implements MocapPacketS2C.Server
	{
		@Override public void respond(MocapPacketC2S packet)
		{
			//? if >=1.21.8 {
			ClientPacketDistributor.sendToServer(packet);
			//?} elif <1.20.4 {
			/*CHANNEL.sendToServer(packet);
			*///?} elif =1.20.4 {
			/*PacketDistributor.SERVER.noArg().send(packet);
			*///?} elif >=1.20.6 && <1.21.8 {
			/*PacketDistributor.sendToServer(packet);
			*///?}
		}
	}
}
