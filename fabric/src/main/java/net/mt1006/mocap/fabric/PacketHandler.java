package net.mt1006.mocap.fabric;

import net.minecraft.network.FriendlyByteBuf;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.network.MocapPacketC2S;
import net.mt1006.mocap.network.MocapPacketS2C;

public class PacketHandler
{
	public static void register()
	{
		ServerPlayNetworking.registerGlobalReceiver(MocapPacketC2S.ID, (server, player, handler, buf, sender) ->
		{
			MocapPacketC2S packet = new MocapPacketC2S(buf);
			server.execute(() -> packet.handle(new Client(player, sender)));
		});

		if (!MocapMod.isDedicatedServer) { registerClient(); }
	}

	private static void registerClient()
	{
		ClientPlayNetworking.registerGlobalReceiver(MocapPacketS2C.ID, (client, handler, buf, sender) ->
		{
			MocapPacketS2C packet = new MocapPacketS2C(buf);
			client.execute(() -> packet.handle(new Server(sender)));
		});
	}

	public static FriendlyByteBuf toBuffer(MocapPacketC2S packet)
	{
		FriendlyByteBuf buf = PacketByteBufs.create();
		packet.write(buf);
		return buf;
	}

	public static FriendlyByteBuf toBuffer(MocapPacketS2C packet)
	{
		FriendlyByteBuf buf = PacketByteBufs.create();
		packet.write(buf);
		return buf;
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

		@Override public ServerPlayer getPlayer()
		{
			return player;
		}

		@Override public void respond(MocapPacketS2C packet)
		{
			sender.sendPacket(MocapPacketS2C.ID, toBuffer(packet));
		}
	}

	public static class Server implements MocapPacketS2C.Server
	{
		private final PacketSender sender;

		public Server(PacketSender sender)
		{
			this.sender = sender;
		}

		@Override public void respond(MocapPacketC2S packet)
		{
			sender.sendPacket(MocapPacketC2S.ID, toBuffer(packet));
		}
	}
}
