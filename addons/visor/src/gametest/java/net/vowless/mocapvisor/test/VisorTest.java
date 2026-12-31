package net.vowless.mocapvisor.test;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.vowless.mocapvisor.test.harness.ClientGameTestContext;
import net.vowless.mocapvisor.test.harness.FabricClientGameTest;
import net.vowless.mocapvisor.test.harness.TestSingleplayerContext;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.vmstudio.visor.api.common.network.buffer.PoseDataBuffer;
import org.vmstudio.visor.api.common.network.buffer.PoseElementBuffer;
import org.vmstudio.visor.api.common.network.buffer.PoseHandsBuffer;
import org.vmstudio.visor.api.common.network.buffer.PoseTrackersBuffer;
import org.vmstudio.visor.api.common.player.VRBodyPartType;
import org.vmstudio.visor.core.client.player.VRClientPlayers;
import org.vmstudio.visor.core.server.VisorServerImpl;
import org.vmstudio.visor.core.server.player.VRServerPlayerImpl;
import org.vmstudio.visor.core.server.player.VisorServerPlayerImpl;

/**
 * Without a headset the Visor client keeps the VR players it hears of in a list it only reads in VR, so the test looks there.
 * The player is in VR for a while (the server gets a pose as if a headset sent it). The actor has to become a VR player
 * for the client when it jumps forward, with the recorded head position, and stop being one on the server when it jumps back.
 */
public class VisorTest implements FabricClientGameTest
{
	@Override public void runTest(ClientGameTestContext ctx)
	{
		ctx.runOnClient((minecraft) -> minecraft.options.pauseOnLostFocus = false);
		try (TestSingleplayerContext world = ctx.worldBuilder().adjustSettings((state) -> state.setAllowCommands(true)).create())
		{
			ctx.waitTicks(100);
			command(ctx, world, "mocap settings recording start_instantly true");
			command(ctx, world, "mocap recording start");
			ctx.waitTicks(20);
			// the jumps mark when VR starts and stops, client and server ticks don't always match one to one
			world.getServer().runOnServer((server) ->
			{
				ServerPlayer player = player(server);
				player.teleportTo(player.getX() + 4, player.getY(), player.getZ());
				VisorServerImpl.INSTANCE.removePlayer(player);
				VRServerPlayerImpl vrPlayer = new VRServerPlayerImpl(player);
				VisorServerImpl.INSTANCE.addVisorPlayer(vrPlayer);
				vrPlayer.setFullHeight(1.8f);
				vrPlayer.receivedPosePacket(new PoseDataBuffer(element(VRBodyPartType.HEAD, 0.0f, 1.6f, 0.0f),
						element(VRBodyPartType.MAIN_HAND, 0.3f, 1.2f, -0.4f), element(VRBodyPartType.OFFHAND, -0.3f, 1.1f, -0.2f),
						PoseTrackersBuffer.createEmpty(), PoseHandsBuffer.createEmpty()));
			});
			ctx.waitTicks(60);
			world.getServer().runOnServer((server) ->
			{
				ServerPlayer player = player(server);
				player.teleportTo(player.getX() - 4, player.getY(), player.getZ());
				VisorServerImpl.INSTANCE.removePlayer(player);
			});
			ctx.waitTicks(40);
			command(ctx, world, "mocap recording stop");
			command(ctx, world, "mocap recording save vr");

			// a Visor client without VR, like the ones that watch the actor
			world.getServer().runOnServer((server) -> VisorServerImpl.INSTANCE.addVisorPlayer(new VisorServerPlayerImpl(player(server))));
			command(ctx, world, "execute positioned ~ ~ ~3 run mocap playback start_at vr ~ ~ ~");
			int vrAt = -1, serverOffAt = -1, jumpAt = -1, backAt = -1;
			boolean wasVR = false;
			float head = Float.NaN;
			double lastX = Double.NaN;
			for (int tick = 0; tick < 160 && serverOffAt < 0; tick++)
			{
				double[] state = world.getServer().computeOnServer((server) -> new double[]{actor(server).getX(),
						VisorServerImpl.INSTANCE.getVisorPlayer(actor(server).getUUID()) instanceof VRServerPlayerImpl ? 1 : 0}); // in one call, the server can tick between two
				double x = state[0];
				if (!Double.isNaN(lastX) && Math.abs(x - lastX) > 2.0) { if (jumpAt < 0) { jumpAt = tick; } else if (backAt < 0) { backAt = tick; } }
				lastX = x;
				boolean serverVR = state[1] == 1;
				if (serverVR) { wasVR = true; }
				if (wasVR && !serverVR && serverOffAt < 0) { serverOffAt = tick; }
				boolean vr = ctx.computeOnClient((minecraft) -> minecraft.level.players().stream().filter((p) -> p != minecraft.player)
						.anyMatch((p) -> VRClientPlayers.getPacketReceiver(p.getUUID()) != null));
				if (vr && vrAt < 0)
				{
					vrAt = tick;
					head = world.getServer().computeOnServer((server) -> ((VRServerPlayerImpl)VisorServerImpl.INSTANCE.getVisorPlayer(actor(server).getUUID()))
							.getPoseDataBuffer().hmd().position().y());
				}
				ctx.waitTick();
			}
			System.out.println("VR: actor in VR for the client from tick " + vrAt + ", off on the server at " + serverOffAt + ", jumps at " + jumpAt + " and " + backAt + ", head at " + head);
			check(vrAt >= 0 && Math.abs(vrAt - jumpAt) <= 5, "client should see the actor in VR when it jumps, got " + vrAt + " and jump " + jumpAt);
			check(Math.abs(head - 1.6f) < 0.01f, "actor should have the recorded head position, got " + head);
			check(serverOffAt >= 0 && Math.abs(serverOffAt - backAt) <= 3, "actor should leave VR when it jumps back, got " + serverOffAt + " and jump " + backAt);
			command(ctx, world, "mocap playback stop_all");
			ctx.waitTicks(3);
		}
		System.out.println("VR: test passed");
	}

	private static PoseElementBuffer element(VRBodyPartType type, float x, float y, float z)
	{
		return new PoseElementBuffer(type, new Vector3f(x, y, z), new Quaternionf());
	}

	private static ServerPlayer actor(MinecraftServer server)
	{
		return player(server).level().players().stream().filter((p) -> p != player(server)).map((p) -> (ServerPlayer)p).findFirst().orElseThrow(() -> new AssertionError("VR FAILED: no actor"));
	}

	private static ServerPlayer player(MinecraftServer server)
	{
		return server.getPlayerList().getPlayers().get(0);
	}

	private static void command(ClientGameTestContext ctx, TestSingleplayerContext world, String command)
	{
		world.getServer().runOnServer((server) -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "execute as @a[limit=1] at @s run " + command));
		ctx.waitTick();
	}

	private static void check(boolean condition, String message)
	{
		if (!condition) { throw new AssertionError("VR FAILED: " + message); }
	}
}
