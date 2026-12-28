//? if <1.20.2 {
/*package net.mt1006.mocap.neoforge;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.network.MocapPacketC2S;
import net.mt1006.mocap.network.MocapPacketS2C;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.simple.SimpleChannel;
import org.jetbrains.annotations.Nullable;

public class PacketHandler
{
	private static final String VERSION = "1";
	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation(MocapMod.MOD_ID, "neoforge"),
			() -> VERSION, (version) -> true, (version) -> true); // allows joining without this mod

	public static void register()
	{
		CHANNEL.messageBuilder(MocapPacketC2S.class, 0, NetworkDirection.PLAY_TO_SERVER)
				.encoder(MocapPacketC2S::write).decoder(MocapPacketC2S::new)
				.consumerMainThread((packet, ctx) -> packet.handle(new Client(ctx.get().getSender()))).add();
		CHANNEL.messageBuilder(MocapPacketS2C.class, 1, NetworkDirection.PLAY_TO_CLIENT)
				.encoder(MocapPacketS2C::write).decoder(MocapPacketS2C::new)
				.consumerMainThread((packet, ctx) -> packet.handle(new Server())).add();
	}

	public static void sendToClient(ServerPlayer player, MocapPacketS2C packet)
	{
		CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
	}

	public static class Client implements MocapPacketC2S.Client
	{
		private final @Nullable ServerPlayer player;

		public Client(@Nullable ServerPlayer player)
		{
			this.player = player;
		}

		@Override public @Nullable ServerPlayer getPlayer()
		{
			return player;
		}

		@Override public void respond(MocapPacketS2C packet)
		{
			if (player == null || !CHANNEL.isRemotePresent(player.connection.connection)) { return; }
			sendToClient(player, packet);
		}
	}

	public static class Server implements MocapPacketS2C.Server
	{
		@Override public void respond(MocapPacketC2S packet)
		{
			CHANNEL.sendToServer(packet);
		}
	}
}

*///?}