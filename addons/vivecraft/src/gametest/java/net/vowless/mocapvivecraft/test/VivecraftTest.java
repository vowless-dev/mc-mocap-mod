package net.vowless.mocapvivecraft.test;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.vowless.mocapvivecraft.test.harness.ClientGameTestContext;
import net.vowless.mocapvivecraft.test.harness.FabricClientGameTest;
import net.vowless.mocapvivecraft.test.harness.TestSingleplayerContext;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.vivecraft.api.data.FBTMode;
import org.vivecraft.client.ClientVRPlayers;
import org.vivecraft.common.network.Pose;
import org.vivecraft.common.network.VrPlayerState;
import org.vivecraft.server.ServerVRPlayers;
import org.vivecraft.server.ServerVivePlayer;

/** The player is in VR for a while (the server gets a pose as if a headset sent it), the actor has to be a VR player for the client during that time only. */
public class VivecraftTest implements FabricClientGameTest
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
				ServerVivePlayer vivePlayer = ServerVRPlayers.getPlayersWithVivecraft(server).computeIfAbsent(player.getUUID(), (uuid) -> new ServerVivePlayer(player));
				vivePlayer.setVrPlayerState(new VrPlayerState(false, pose(0.0f, 1.6f, 0.0f), false, pose(0.3f, 1.2f, -0.4f), false, pose(-0.3f, 1.1f, -0.2f),
						FBTMode.ARMS_ONLY, null, null, null, null, null, null, null));
				vivePlayer.setVR(true);
			});
			ctx.waitTicks(60);
			world.getServer().runOnServer((server) ->
			{
				ServerPlayer player = player(server);
				player.teleportTo(player.getX() - 4, player.getY(), player.getZ());
				ServerVRPlayers.getVivePlayer(player).setVR(false);
			});
			ctx.waitTicks(40);
			command(ctx, world, "mocap recording stop");
			command(ctx, world, "mocap recording save vr");

			command(ctx, world, "execute positioned ~ ~ ~3 run mocap playback start_at vr ~ ~ ~");
			int vrAt = -1, desktopAt = -1, jumpAt = -1, backAt = -1;
			double lastX = Double.NaN;
			for (int tick = 0; tick < 160 && desktopAt < 0; tick++)
			{
				double x = world.getServer().computeOnServer((server) -> actor(server).getX());
				if (!Double.isNaN(lastX) && Math.abs(x - lastX) > 2.0) { if (jumpAt < 0) { jumpAt = tick; } else if (backAt < 0) { backAt = tick; } }
				lastX = x;
				boolean vr = ctx.computeOnClient((minecraft) -> minecraft.level.players().stream().filter((p) -> p != minecraft.player)
						.anyMatch((p) -> ClientVRPlayers.getInstance().isVRPlayer(p.getUUID())));
				if (vr && vrAt < 0) { vrAt = tick; }
				if (!vr && vrAt >= 0 && desktopAt < 0) { desktopAt = tick; }
				ctx.waitTick();
			}
			System.out.println("VR: actor in VR from tick " + vrAt + " to " + desktopAt + ", jumps at " + jumpAt + " and " + backAt);
			check(vrAt >= 0 && Math.abs(vrAt - jumpAt) <= 3, "client should see the actor in VR when it jumps, got " + vrAt + " and jump " + jumpAt);
			check(desktopAt >= 0 && Math.abs(desktopAt - backAt) <= 3, "actor should leave VR when it jumps back, got " + desktopAt + " and jump " + backAt);
			command(ctx, world, "mocap playback stop_all");
			ctx.waitTicks(3);
		}
		System.out.println("VR: test passed");
	}

	private static Pose pose(float x, float y, float z)
	{
		return new Pose(new Vector3f(x, y, z), new Quaternionf());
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
