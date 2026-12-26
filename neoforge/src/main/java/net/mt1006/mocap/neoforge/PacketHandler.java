package net.mt1006.mocap.neoforge;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.network.MocapPacketC2S;
import net.mt1006.mocap.network.MocapPacketS2C;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlerEvent;
import net.neoforged.neoforge.network.handling.PlayPayloadContext;
import net.neoforged.neoforge.network.registration.IPayloadRegistrar;
import org.jetbrains.annotations.Nullable;

@Mod.EventBusSubscriber(modid = MocapMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class PacketHandler
{
	@SubscribeEvent
	public static void register(RegisterPayloadHandlerEvent event)
	{
		IPayloadRegistrar registrar = event.registrar(MocapMod.MOD_ID).versioned("1").optional(); // allows joining without this mod
		registrar.play(MocapPacketC2S.ID, MocapPacketC2S::new, (handler) -> handler.server(PacketHandler::serverReceiver));
		registrar.play(MocapPacketS2C.ID, MocapPacketS2C::new, (handler) -> handler.client(PacketHandler::clientReceiver));
	}

	private static void serverReceiver(MocapPacketC2S packet, PlayPayloadContext ctx)
	{
		ctx.workHandler().execute(() -> packet.handle(new Client(ctx)));
	}

	private static void clientReceiver(MocapPacketS2C packet, PlayPayloadContext ctx)
	{
		ctx.workHandler().execute(() -> packet.handle(new Server()));
	}

	public static class Client implements MocapPacketC2S.Client
	{
		private final @Nullable ServerPlayer player;

		public Client(@Nullable ServerPlayer player)
		{
			this.player = player;
		}

		public Client(PlayPayloadContext ctx)
		{
			Player player = ctx.player().orElse(null);
			this.player = (player instanceof ServerPlayer) ? (ServerPlayer)player : null;
		}

		@Override public @Nullable ServerPlayer getPlayer()
		{
			return player;
		}

		@Override public void respond(MocapPacketS2C packet)
		{
			if (player == null || !player.connection.isConnected(MocapPacketS2C.ID)) { return; }
			PacketDistributor.PLAYER.with(player).send(packet);
		}
	}

	public static class Server implements MocapPacketS2C.Server
	{
		@Override public void respond(MocapPacketC2S packet)
		{
			PacketDistributor.SERVER.noArg().send(packet);
		}
	}
}
