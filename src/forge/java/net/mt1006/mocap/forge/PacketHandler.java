//? if >=1.20.2 {
package net.mt1006.mocap.forge;

//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} elif >=1.20.2 && <1.21.11 {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.server.level.ServerPlayer;
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.network.MocapPacketC2S;
import net.mt1006.mocap.network.MocapPacketS2C;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import org.jetbrains.annotations.Nullable;

public class PacketHandler
{
	//? if >=1.21.11 {
	public static final SimpleChannel CHANNEL = ChannelBuilder.named(Identifier.fromNamespaceAndPath(MocapMod.MOD_ID, "forge"))
	//?} elif >=1.20.2 && <1.21.1 {
	/*public static final SimpleChannel CHANNEL = ChannelBuilder.named(new ResourceLocation(MocapMod.MOD_ID, "forge"))
	*///?} elif >=1.21.1 && <1.21.11 {
	/*public static final SimpleChannel CHANNEL = ChannelBuilder.named(ResourceLocation.fromNamespaceAndPath(MocapMod.MOD_ID, "forge"))
	*///?}
			.networkProtocolVersion(1).optional().simpleChannel(); // allows joining without this mod

	public static void register()
	{
		CHANNEL.messageBuilder(MocapPacketC2S.class, 0)
				//? if >=1.20.6 {
				.encoder(MocapPacketC2S::encode).decoder(MocapPacketC2S::new)
				//?} elif >=1.20.2 && <1.20.6 {
				/*.encoder(MocapPacketC2S::write).decoder(MocapPacketC2S::new)
				*///?}
				.consumerMainThread((packet, ctx) -> packet.handle(new Client(ctx.getSender()))).add();
		CHANNEL.messageBuilder(MocapPacketS2C.class, 1)
				//? if >=1.20.6 {
				.encoder(MocapPacketS2C::encode).decoder(MocapPacketS2C::new)
				//?} elif >=1.20.2 && <1.20.6 {
				/*.encoder(MocapPacketS2C::write).decoder(MocapPacketS2C::new)
				*///?}
				.consumerMainThread((packet, ctx) -> packet.handle(new Server())).add();
	}

	public static void sendToClient(ServerPlayer player, MocapPacketS2C packet)
	{
		CHANNEL.send(packet, PacketDistributor.PLAYER.with(player));
	}

	public static void sendToServer(MocapPacketC2S packet)
	{
		CHANNEL.send(packet, PacketDistributor.SERVER.noArg());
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
			if (player == null || !CHANNEL.isRemotePresent(player.connection.getConnection())) { return; }
			sendToClient(player, packet);
		}
	}

	public static class Server implements MocapPacketS2C.Server
	{
		@Override public void respond(MocapPacketC2S packet)
		{
			PacketHandler.sendToServer(packet);
		}
	}
}

//?}