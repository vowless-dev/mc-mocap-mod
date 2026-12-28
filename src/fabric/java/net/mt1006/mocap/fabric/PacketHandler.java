package net.mt1006.mocap.fabric;

//? if <1.20.2 {
/*import net.minecraft.network.FriendlyByteBuf;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
*///?} elif >=1.20.2 && <1.20.6 {
/*import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.FriendlyByteBuf;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
*///?}
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
//? if >=1.20.6 {
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
//?}
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.network.MocapPacketC2S;
import net.mt1006.mocap.network.MocapPacketS2C;

public class PacketHandler
{
	public static void register()
	{
		//? if >=26.1 {
		PayloadTypeRegistry.serverboundPlay().register(MocapPacketC2S.TYPE, MocapPacketC2S.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(MocapPacketC2S.TYPE, PacketHandler::serverReceiver);
		//?} elif <1.20.6 {
		/*ServerPlayNetworking.registerGlobalReceiver(MocapPacketC2S.ID, (server, player, handler, buf, sender) ->
		{
			MocapPacketC2S packet = new MocapPacketC2S(buf);
			server.execute(() -> packet.handle(new Client(player, sender)));
		});
		*///?} elif >=1.20.6 && <26.1 {
		/*PayloadTypeRegistry.playC2S().register(MocapPacketC2S.TYPE, MocapPacketC2S.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(MocapPacketC2S.TYPE, PacketHandler::serverReceiver);
		*///?}

		//? if >=26.1 {
		PayloadTypeRegistry.clientboundPlay().register(MocapPacketS2C.TYPE, MocapPacketS2C.CODEC);
		if (!MocapMod.isDedicatedServer)
		{
			ClientPlayNetworking.registerGlobalReceiver(MocapPacketS2C.TYPE, PacketHandler::clientReceiver);
		}
		//?} elif <1.20.6 {
		/*if (!MocapMod.isDedicatedServer) { registerClient(); }
		*///?} elif >=1.20.6 && <26.1 {
		/*PayloadTypeRegistry.playS2C().register(MocapPacketS2C.TYPE, MocapPacketS2C.CODEC);
		if (!MocapMod.isDedicatedServer)
		{
			ClientPlayNetworking.registerGlobalReceiver(MocapPacketS2C.TYPE, PacketHandler::clientReceiver);
		}
		*///?}
	}

	//? if >=1.20.6 {
	private static void serverReceiver(MocapPacketC2S packet, ServerPlayNetworking.Context ctx)
	//?} elif <1.20.6 {
	/*private static void registerClient()
	*///?}
	{
		//? if >=1.21.8 {
		ctx.player().level().getServer().execute(() -> packet.handle(new Client(ctx)));
		//?} elif <1.20.6 {
		/*ClientPlayNetworking.registerGlobalReceiver(MocapPacketS2C.ID, (client, handler, buf, sender) ->
		{
			MocapPacketS2C packet = new MocapPacketS2C(buf);
			client.execute(() -> packet.handle(new Server(sender)));
		});
		*///?} elif >=1.20.6 && <1.21.8 {
		/*ctx.player().server.execute(() -> packet.handle(new Client(ctx)));
		*///?}
	}

	//? if >=1.20.6 {
	private static void clientReceiver(MocapPacketS2C packet, ClientPlayNetworking.Context ctx)
	//?} elif <1.20.2 {
	/*public static FriendlyByteBuf toBuffer(MocapPacketC2S packet)
	*///?} elif >=1.20.2 && <1.20.6 {
	/*public static FriendlyByteBuf toBuffer(CustomPacketPayload packet)
	*///?}
	{
		//? if >=1.20.6 {
		ctx.client().execute(() -> packet.handle(new Server(ctx)));
		//?} elif <1.20.2 {
		/*FriendlyByteBuf buf = PacketByteBufs.create();
		packet.write(buf);
		return buf;
	}

	public static FriendlyByteBuf toBuffer(MocapPacketS2C packet)
	{
		FriendlyByteBuf buf = PacketByteBufs.create();
		packet.write(buf);
		return buf;
		*///?} elif >=1.20.2 && <1.20.6 {
		/*FriendlyByteBuf buf = PacketByteBufs.create();
		packet.write(buf);
		return buf;
		*///?}
	}

	public static class Client implements MocapPacketC2S.Client
	{
		private final ServerPlayer player;
		private final PacketSender sender;

		public Client(ServerPlayer player, PacketSender sender)
		{
			this.player = player;
			this.sender = sender;
		}

		//? if >=1.20.6 {
		public Client(ServerPlayNetworking.Context ctx)
		{
			player = ctx.player();
			sender = ctx.responseSender();
		}

		//?}
		@Override public ServerPlayer getPlayer()
		{
			return player;
		}

		@Override public void respond(MocapPacketS2C packet)
		{
			//? if >=1.20.6 {
			sender.sendPacket(packet);
			//?} elif <1.20.2 {
			/*sender.sendPacket(MocapPacketS2C.ID, toBuffer(packet));
			*///?} elif >=1.20.2 && <1.20.6 {
			/*sender.sendPacket(packet.id(), toBuffer(packet));
			*///?}
		}
	}

	public static class Server implements MocapPacketS2C.Server
	{
		private final PacketSender sender;

		//? if >=1.20.6 {
		public Server(ClientPlayNetworking.Context ctx)
		//?} elif <1.20.6 {
		/*public Server(PacketSender sender)
		*///?}
		{
			//? if >=1.20.6 {
			sender = ctx.responseSender();
			//?} elif <1.20.6 {
			/*this.sender = sender;
			*///?}
		}

		@Override public void respond(MocapPacketC2S packet)
		{
			//? if >=1.20.6 {
			sender.sendPacket(packet);
			//?} elif <1.20.2 {
			/*sender.sendPacket(MocapPacketC2S.ID, toBuffer(packet));
			*///?} elif >=1.20.2 && <1.20.6 {
			/*sender.sendPacket(packet.id(), toBuffer(packet));
			*///?}
		}
	}
}
