package net.vowless.mocapparcool.test;

//? if >=1.21.3 {
import com.alrex.parcool.common.action.impl.ClingToCliff;
import com.alrex.parcool.common.action.impl.Dodge;
import com.alrex.parcool.common.action.impl.FastRun;
import com.alrex.parcool.common.action.impl.WallJump;
import com.alrex.parcool.common.network.payload.ActionStatePayload;
import com.alrex.parcool.common.network.payload.ActionStatePayload.Entry;
//?} elif <1.21.3 {
/*import com.alrex.parcool.api.action.ActionEntry;
import com.alrex.parcool.common.action.ParCoolActions;
import com.alrex.parcool.common.network.ActionGroupStatePacket;
import com.alrex.parcool.common.network.ActionStateSetPacket;
import com.alrex.parcool.common.network.MultiPlayerActionPacket;
import com.alrex.parcool.common.network.PlayerActionPacket;
*///?}
import com.mojang.authlib.GameProfile;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
//? if >=1.21.8 {
import io.netty.channel.ChannelFutureListener;
//?}
import io.netty.channel.embedded.EmbeddedChannel;
//? if <1.21.3 {
/*import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
*///?}
import net.minecraft.network.Connection;
//? if <1.21.8 {
/*import net.minecraft.network.PacketSendListener;
*///?}
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
//? if >=1.21.3 {
import net.minecraft.server.level.ServerLevel;
//?}
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
//? if >=1.21.3 {
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
//?} elif <1.21.3 {
/*import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
*///?}
import org.jetbrains.annotations.Nullable;

//? if >=1.21.3 {
import java.nio.ByteBuffer;
//?}
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

//? if >=1.21.3 {
/** Checks on a dedicated server ("gradlew runServer -PclientTest"), without client classes, what is sent to someone who sees the actor. */
@EventBusSubscriber(modid = "mocap_parcool", value = Dist.DEDICATED_SERVER)
//?} elif <1.21.3 {
/*/^* Checks on a dedicated server ("gradlew runGameTestServer -PclientTest"), without client classes, what is sent to someone who sees the actor. ^/
@GameTestHolder("mocap_parcool")
@PrefixGameTestTemplate(false)
*///?}
public class ServerTest
{
	//? if >=1.21.3 {
	private static final List<String> seen = new ArrayList<>(), seenByLateViewer = new ArrayList<>();
	private static final byte[] CLING = ByteBuffer.allocate(16).putDouble(0.0).putDouble(1.0).array(), ARM = ByteBuffer.allocate(4).putFloat(0.5f).array(),
			DODGE = ByteBuffer.allocate(20).putInt(2).putDouble(1.0).putDouble(0.0).array(),
			WALL_JUMP = ByteBuffer.allocate(41).putDouble(0.0).putDouble(1.0).putDouble(0.0).putDouble(1.0).putDouble(0.0).put((byte)1).array();
	private static ServerPlayer player, viewer, lateViewer;
	private static int ticks = 0;
	//?} elif <1.21.3 {
	/*@GameTest(template = "igloo/top", templateNamespace = "minecraft", timeoutTicks = 400)
	public static void moves(GameTestHelper helper)
	{
		List<String> seen = new ArrayList<>();
		ServerPlayer player = join(helper, "Recorded", null), viewer = join(helper, "Viewer", seen);
		helper.onEachTick(() -> { player.doTick(); viewer.doTick(); });
	*///?}

	//? if >=1.21.3 {
	@SubscribeEvent public static void onTick(ServerTickEvent.Pre event)
	{
		MinecraftServer server = event.getServer();
		switch (++ticks)
	//?} elif <1.21.3 {
		/*helper.runAtTickTime(5, () -> command(player, "mocap settings recording start_instantly true"));
		helper.runAtTickTime(10, () -> command(player, "mocap recording start"));
		helper.runAtTickTime(20, () -> send(player, ActionGroupStatePacket.Type.START, ParCoolActions.HANG_ON, new byte[] {0, 2, 1, 1}));
		helper.runAtTickTime(40, () -> send(player, ActionGroupStatePacket.Type.FINISH, ParCoolActions.HANG_ON, new byte[0]));
		helper.runAtTickTime(50, () -> send(player, ActionGroupStatePacket.Type.START, ParCoolActions.WALL_JUMP, new byte[] {2, 1}));
		helper.runAtTickTime(60, () -> send(player, ActionGroupStatePacket.Type.START, ParCoolActions.CASTAWAY, new byte[0]));
		helper.runAtTickTime(75, () -> send(player, ActionGroupStatePacket.Type.FINISH, ParCoolActions.CASTAWAY, new byte[0]));
		helper.runAtTickTime(90, () -> command(player, "mocap recording stop"));
		helper.runAtTickTime(94, () -> command(player, "mocap recording save servertest"));
		helper.runAtTickTime(100, () -> { seen.clear(); command(player, "mocap playback start servertest"); });
		helper.runAtTickTime(200, () ->
	*///?}
		{
			//? if >=1.21.3 {
			case 40 -> { player = join(server, "Recorded", null); viewer = join(server, "Viewer", seen); }
			case 60 -> command("mocap settings recording start_instantly true");
			case 65 -> command("mocap recording start");
			case 80 -> send(new Entry(ClingToCliff.class, Entry.Type.Start, CLING));
			case 90 -> send(new Entry(ClingToCliff.class, Entry.Type.Normal, ARM));
			case 100 -> send(new Entry(ClingToCliff.class, Entry.Type.Finish, new byte[0]));
			case 110 -> send(new Entry(WallJump.class, Entry.Type.Start, WALL_JUMP), new Entry(WallJump.class, Entry.Type.Finish, new byte[0]));
			case 120 -> send(new Entry(Dodge.class, Entry.Type.Start, DODGE));
			case 130 -> send(new Entry(Dodge.class, Entry.Type.Finish, new byte[0]));
			case 140 -> send(new Entry(FastRun.class, Entry.Type.Start, new byte[0]));
			case 340 -> send(new Entry(FastRun.class, Entry.Type.Finish, new byte[0]));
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
		List<String> expected = List.of(toString(new Entry(ClingToCliff.class, Entry.Type.Start, CLING)), toString(new Entry(ClingToCliff.class, Entry.Type.Normal, ARM)), "Finish ClingToCliff []",
				toString(new Entry(WallJump.class, Entry.Type.Start, WALL_JUMP)), "Finish WallJump []", toString(new Entry(Dodge.class, Entry.Type.Start, DODGE)), "Finish Dodge []",
				"Start FastRun []", "Finish FastRun []");
		boolean success = seen.equals(expected) && seenByLateViewer.equals(List.of("Start FastRun []", "Finish FastRun []"));
		System.out.println("ST: " + (success ? "test passed" : "FAILED, expected " + expected));
		System.out.flush();
		Runtime.getRuntime().halt(success ? 0 : 1);
			//?} elif <1.21.3 {
			/*System.out.println("ST: " + FMLEnvironment.dist + ", seen " + seen);
			List<String> expected = List.of("START parcool:hang_on", "FINISH parcool:hang_on", "START parcool:wall_jump", "START parcool:castaway", "FINISH parcool:castaway");
			boolean success = seen.equals(expected);
			System.out.println("ST: " + (success ? "test passed" : "FAILED, expected " + expected));
			if (success) { helper.succeed(); } else { helper.fail("wrong moves"); }
		});
			*///?}
	}

	/** Same as a packet from the client of the player. */
	//? if >=1.21.3 {
	private static void send(Entry... entries)
	//?} elif <1.21.3 {
	/*private static void send(ServerPlayer player, ActionGroupStatePacket.Type type, ActionEntry<?> entry, byte[] data)
	*///?}
	{
		//? if >=1.21.3 {
		new ActionStatePayload(player.getUUID(), List.of(entries)).processPlayer(player);
		//?} elif <1.21.3 {
		/*ActionStateSetPacket packet = new ActionStateSetPacket();
		packet.add(new ActionGroupStatePacket(entry.id().getNamespace(), List.of(new ActionGroupStatePacket.Entry(type, entry, data))));
		try { PlayerActionPacket.HANDLER.handleInLogicalServer(new PlayerActionPacket(packet), player, null); }
		catch (Throwable e) { System.out.println("ST: ParCool itself failed on the server at " + type + " " + entry.id() + ": " + e); }
		*///?}
	}

	//? if >=1.21.3 {
	private static ServerPlayer join(MinecraftServer server, String name, @Nullable List<String> seen)
	//?} elif <1.21.3 {
	/*private static ServerPlayer join(GameTestHelper helper, String name, @Nullable List<String> seen)
	*///?}
	{
		//? if >=1.21.3 {
		ServerLevel level = server.overworld();
		//?} elif <1.21.3 {
		/*MinecraftServer server = helper.getLevel().getServer();
		*///?}
		CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), name), false);
		//? if >=1.21.3 {
		ServerPlayer player = new ServerPlayer(server, level, cookie.gameProfile(), ClientInformation.createDefault());
		//?} elif <1.21.3 {
		/*ServerPlayer player = new ServerPlayer(server, helper.getLevel(), cookie.gameProfile(), ClientInformation.createDefault());
		*///?}
		Connection connection = new Connection(PacketFlow.SERVERBOUND);
		new EmbeddedChannel(connection);
		server.getPlayerList().placeNewPlayer(connection, player, cookie);
		player.connection = new ServerGamePacketListenerImpl(server, connection, player, cookie)
		{
			@Override public void send(Packet<?> packet) { send(packet, null); }

			//? if >=1.21.8 {
			@Override public void send(Packet<?> packet, @Nullable ChannelFutureListener listener)
			//?} elif <1.21.8 {
			/*@Override public void send(Packet<?> packet, @Nullable PacketSendListener listener)
			*///?}
			{
				//? if >=1.21.3 {
				if (seen != null && packet instanceof ClientboundCustomPayloadPacket custom && custom.payload() instanceof ActionStatePayload moves) { read(moves, seen); }
				//?} elif <1.21.3 {
				/*if (seen != null && packet instanceof ClientboundCustomPayloadPacket custom && custom.payload() instanceof MultiPlayerActionPacket moves) { read(moves, seen); }
				*///?}
			}
		};
		//? if >=1.21.3 {
		player.setPos(level.getSharedSpawnPos().getBottomCenter());
		//?} elif <1.21.3 {
		/*Vec3 pos = helper.absoluteVec(new Vec3(2.0, 2.0, 2.0));
		player.teleportTo(helper.getLevel(), pos.x, pos.y, pos.z, 0.0f, 0.0f);
		*///?}
		return player;
	}

	/** Read from bytes, like by a client. */
	//? if >=1.21.3 {
	private static void read(ActionStatePayload payload, List<String> seen)
	//?} elif <1.21.3 {
	/*private static void read(MultiPlayerActionPacket packet, List<String> seen)
	*///?}
	{
		ByteBuf buf = Unpooled.buffer();
		//? if >=1.21.3 {
		ActionStatePayload.CODEC.encode(buf, payload);
		ActionStatePayload.CODEC.decode(buf).states().forEach((entry) -> seen.add(toString(entry)));
		//?} elif <1.21.3 {
		/*MultiPlayerActionPacket.HANDLER.encode(buf, packet);
		int players = buf.readInt();
		for (int i = 0; i < players; i++)
		{
			buf.skipBytes(17);
			int groups = buf.readInt();
			for (int j = 0; j < groups; j++)
			{
				for (ActionGroupStatePacket.Entry entry : ActionGroupStatePacket.HANDLER.decode(buf).entries())
				{
					if (entry.type() != ActionGroupStatePacket.Type.DATA) { seen.add(entry.type() + " " + entry.entry().id()); }
				}
			}
		}
		*///?}
	}

	//? if >=1.21.3 {
	private static String toString(Entry entry)
	//?} elif <1.21.3 {
	/*private static void command(ServerPlayer player, String command)
	*///?}
	{
		//? if >=1.21.3 {
		return entry.type() + " " + entry.action().getSimpleName() + " " + java.util.Arrays.toString(entry.data()).replace(" ", "");
	}

	private static void command(String command)
	{
		player.getServer().getCommands().performPrefixedCommand(player.createCommandSourceStack().withPermission(4), command);
		//?} elif <1.21.3 {
		/*player.server.getCommands().performPrefixedCommand(player.createCommandSourceStack().withPermission(4), command);
		*///?}
	}
}
