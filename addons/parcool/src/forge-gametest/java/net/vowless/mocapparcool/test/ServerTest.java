package net.vowless.mocapparcool.test;

import com.alrex.parcool.common.action.impl.ClingToCliff;
import com.alrex.parcool.common.action.impl.Dodge;
import com.alrex.parcool.common.action.impl.FastRun;
import com.alrex.parcool.common.action.impl.WallJump;
import com.alrex.parcool.common.action.Action;
import com.alrex.parcool.common.action.ActionList;
import com.alrex.parcool.common.network.SyncActionStateMessage;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.network.Connection;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.ICustomPacket;
import net.minecraftforge.network.NetworkDirection;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Checks on a dedicated server (with the finished files), without client classes, what is sent to someone who sees the actor. */
@Mod.EventBusSubscriber(modid = "mocap_parcool_test", value = Dist.DEDICATED_SERVER)
public class ServerTest
{
	private static final List<String> seen = new ArrayList<>(), seenByLateViewer = new ArrayList<>();
	private static final byte[] CLING = ByteBuffer.allocate(16).putDouble(0.0).putDouble(1.0).array(), ARM = ByteBuffer.allocate(4).putFloat(0.5f).array(),
			DODGE = ByteBuffer.allocate(4).putInt(2).array(),
			//? if >=1.20.4 {
			WALL_JUMP = ByteBuffer.allocate(41).putDouble(0.0).putDouble(1.0).putDouble(0.0).putDouble(1.0).putDouble(0.0).put((byte)1).array();
			//?} elif <1.20.4 {
			/*WALL_JUMP = ByteBuffer.allocate(33).putDouble(0.0).putDouble(1.0).putDouble(1.0).putDouble(0.0).put((byte)1).array();
			*///?}
	private static final List<String> TYPES = List.of("Normal", "Start", "Finish");
	private static final int MESSAGE_ID = 3;
	private static ServerPlayer player, viewer, lateViewer;
	private static int ticks = 0;

	@SubscribeEvent public static void onTick(TickEvent.ServerTickEvent event)
	{
		if (event.phase != TickEvent.Phase.START) { return; }
		MinecraftServer server = event.getServer();
		switch (++ticks)
		{
			case 40 -> { player = join(server, "Recorded", null); viewer = join(server, "Viewer", seen); }
			case 60 -> command("mocap settings recording start_instantly true");
			case 65 -> command("mocap recording start");
			case 80 -> send(new Entry(ClingToCliff.class, "Start", CLING));
			case 90 -> send(new Entry(ClingToCliff.class, "Normal", ARM));
			case 100 -> send(new Entry(ClingToCliff.class, "Finish", new byte[0]));
			case 110 -> send(new Entry(WallJump.class, "Start", WALL_JUMP), new Entry(WallJump.class, "Finish", new byte[0]));
			case 120 -> send(new Entry(Dodge.class, "Start", DODGE));
			case 130 -> send(new Entry(Dodge.class, "Finish", new byte[0]));
			case 140 -> send(new Entry(FastRun.class, "Start", new byte[0]));
			case 340 -> send(new Entry(FastRun.class, "Finish", new byte[0]));
			case 350 -> command("mocap recording stop");
			case 354 -> command("mocap recording save servertest");
			case 360 -> { seen.clear(); command("mocap playback start servertest"); }
			case 445 -> lateViewer = join(server, "Late", seenByLateViewer);
			case 700 -> check();
		}

		// packets arrive before players tick
		for (ServerPlayer p : server.getPlayerList().getPlayers())
		{
			p.connection.chunkSender.onChunkBatchReceivedByClient(64.0f); // like a real client
			server.overworld().getChunkSource().move(p);
			p.doTick();
		}
	}

	private static void check()
	{
		System.out.println("ST: seen " + seen + ", by late viewer " + seenByLateViewer);
		List<String> expected = List.of(toString(new Entry(ClingToCliff.class, "Start", CLING)), toString(new Entry(ClingToCliff.class, "Normal", ARM)), "Finish ClingToCliff []",
				toString(new Entry(WallJump.class, "Start", WALL_JUMP)), "Finish WallJump []", toString(new Entry(Dodge.class, "Start", DODGE)), "Finish Dodge []",
				"Start FastRun []", "Finish FastRun []");
		boolean success = seen.equals(expected) && seenByLateViewer.equals(List.of("Start FastRun []", "Finish FastRun []"));
		System.out.println("ST: " + (success ? "test passed" : "FAILED, expected " + expected));
		System.out.flush();
		Runtime.getRuntime().halt(success ? 0 : 1);
	}

	/** Same as a packet from the client of the player. */
	private static void send(Entry... entries)
	{
		FriendlyByteBuf data = new FriendlyByteBuf(Unpooled.buffer());
		for (Entry entry : entries)
		{
			data.writeShort(ActionList.getIndexOf(entry.action)).writeByte(TYPES.indexOf(entry.type)).writeInt(entry.data.length).writeBytes(entry.data);
		}
		FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
		buf.writeUUID(player.getUUID()).writeInt(data.readableBytes()).writeBytes(data);
		SyncActionStateMessage.decode(buf).handleServer(new CustomPayloadEvent.Context(player.connection.getConnection(), NetworkDirection.PLAY_TO_SERVER));
	}

	private static ServerPlayer join(MinecraftServer server, String name, @Nullable List<String> seen)
	{
		ServerLevel level = server.overworld();
		CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), name));
		ServerPlayer player = new ServerPlayer(server, level, cookie.gameProfile(), ClientInformation.createDefault());
		Connection connection = new Connection(PacketFlow.SERVERBOUND)
		{
			@Override public void send(Packet<?> packet) { send(packet, null, true); }

			@Override public void send(Packet<?> packet, @Nullable PacketSendListener listener) { send(packet, listener, true); }

			@Override public void send(Packet<?> packet, @Nullable PacketSendListener listener, boolean flush)
			{
				if (seen != null && packet instanceof ICustomPacket<?> custom && custom.getName().toString().equals("parcool:message")) { read(custom.getInternalData(), seen); }
			}
		};
		new EmbeddedChannel(connection);
		connection.channel().attr(Connection.ATTRIBUTE_SERVERBOUND_PROTOCOL).set(ConnectionProtocol.PLAY.codec(PacketFlow.SERVERBOUND));
		connection.channel().attr(Connection.ATTRIBUTE_CLIENTBOUND_PROTOCOL).set(ConnectionProtocol.PLAY.codec(PacketFlow.CLIENTBOUND));
		server.getPlayerList().placeNewPlayer(connection, player, cookie);
		player.setPos(Vec3.atBottomCenterOf(level.getSharedSpawnPos()));
		return player;
	}

	/** Only packets with moves are read, they begin with the number of the message in the channel of ParCool. */
	private static void read(FriendlyByteBuf original, List<String> seen)
	{
		FriendlyByteBuf buf = new FriendlyByteBuf(original.copy());
		if (buf.readVarInt() != MESSAGE_ID) { return; }
		buf.readUUID();
		buf.readInt();
		while (buf.isReadable())
		{
			Class<? extends Action> action = ActionList.getByIndex(buf.readShort());
			String type = TYPES.get(buf.readByte());
			byte[] data = new byte[buf.readInt()];
			buf.readBytes(data);
			seen.add(toString(new Entry(action, type, data)));
		}
	}

	private record Entry(Class<? extends Action> action, String type, byte[] data) {}

	private static String toString(Entry entry)
	{
		return entry.type() + " " + entry.action().getSimpleName() + " " + java.util.Arrays.toString(entry.data()).replace(" ", "");
	}

	private static void command(String command)
	{
		player.getServer().getCommands().performPrefixedCommand(player.createCommandSourceStack().withPermission(4), command);
	}
}
