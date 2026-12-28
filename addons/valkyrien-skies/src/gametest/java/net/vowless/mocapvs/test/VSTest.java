package net.vowless.mocapvs.test;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.vowless.mocapvs.test.harness.ClientGameTestContext;
import net.vowless.mocapvs.test.harness.FabricClientGameTest;
import net.vowless.mocapvs.test.harness.TestSingleplayerContext;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.valkyrienskies.core.api.ships.ServerShip;
import org.valkyrienskies.mod.common.VSGameUtilsKt;
import org.valkyrienskies.mod.common.ValkyrienSkiesMod;
import org.valkyrienskies.mod.common.assembly.ShipAssembler;
import org.valkyrienskies.mod.common.util.IEntityDraggingInformationProvider;

import java.util.HashSet;
import java.util.Set;

/** Moves a ship with the player on it and checks if it moves in the same way in playback, with the actor on it. */
public class VSTest implements FabricClientGameTest
{
	private static final double SPEED = 0.1;
	private static final double TURN = 0.02;
	private long ship;

	@Override public void runTest(ClientGameTestContext ctx)
	{
		ctx.runOnClient((minecraft) -> minecraft.options.pauseOnLostFocus = false);
		try (TestSingleplayerContext world = ctx.worldBuilder().adjustSettings((state) -> state.setAllowCommands(true)).create())
		{
			ctx.waitTicks(100);
			command(ctx, world, "mocap settings recording start_instantly true");
			world.getServer().runOnServer((server) ->
			{
				ServerPlayer player = player(server);
				BlockPos center = player.blockPosition().offset(0, 5, 0);
				Set<BlockPos> blocks = new HashSet<>();
				BlockPos.betweenClosed(center.offset(-3, 0, -3), center.offset(3, 0, 3)).forEach((pos) -> blocks.add(pos.immutable()));
				blocks.forEach((pos) -> player.serverLevel().setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState()));
				ship = ShipAssembler.INSTANCE.assembleToShip(player.serverLevel(), blocks, 1.0).getId();
			});
			Vector3d start = world.getServer().computeOnServer((server) -> new Vector3d(ship(server).getTransform().getPositionInWorld()));
			hold(world, start, 0);
			world.getServer().runOnServer((server) -> player(server).teleportTo(start.x + 1.0, start.y + 1.0, start.z));
			for (int i = 0; i < 40; i++) { hold(world, start, 0); ctx.waitTick(); }
			check(world.getServer().computeOnServer((server) -> ((IEntityDraggingInformationProvider)player(server)).getDraggingInformation().isEntityBeingDraggedByAShip()), "player should stand on the ship");

			command(ctx, world, "mocap recording start");
			java.util.List<Vec3> path = new java.util.ArrayList<>();
			for (int i = 0; i < 240; i++)
			{
				hold(world, start, i);
				ctx.waitTick();
				path.add(world.getServer().computeOnServer((server) -> local(server, player(server).position())));
			}
			System.out.println("PATH on the deck " + path.stream().map((p) -> String.format("%.2f %.2f %.2f", p.x - path.get(0).x, p.y - path.get(0).y, p.z - path.get(0).z)).toList());
			Vec3 endLocal = world.getServer().computeOnServer((server) -> local(server, player(server).position()));
			Vector3d end = world.getServer().computeOnServer((server) -> new Vector3d(ship(server).getTransform().getPositionInWorld()));
			System.out.println("VS: player at the end " + endLocal + ", ship moved by " + end.distance(start));
			check(end.distance(start) > 5.0, "ship should move while recording");
			command(ctx, world, "mocap recording stop");
			command(ctx, world, "mocap recording save ship");

			for (int run = 0; run < 2; run++)
			{
				// it's somewhere else when the playback starts
				for (int i = 0; i < 10; i++) { hold(world, new Vector3d(start).add(0.0, 4.0, 10.0), 0); ctx.waitTick(); }
				int startTick = world.getServer().computeOnServer(MinecraftServer::getTickCount);
				command(ctx, world, "mocap playback start ship");
				for (int i = 0; i < 5; i++) { ctx.waitTick(); printDisconnect(ctx); }
				double startDistance = world.getServer().computeOnServer((server) -> ship(server).getTransform().getPositionInWorld().distance(start));
				int elapsed = world.getServer().computeOnServer(MinecraftServer::getTickCount) - startTick; // it already moves
				check(startDistance < SPEED * elapsed + 0.5, "ship should be back at its start, is " + startDistance + " away");

				int samples = 0;
				double maxDistance = 0.0, clientDistance = 0.0, endDistance = 100.0;
				for (int i = 0; i < 600; i++) // until the playback is over
				{
					ctx.waitTick();
					double[] result = world.getServer().computeOnServer((server) -> actor(server) == null ? null
							: new double[] {distanceToPath(path, local(server, actor(server).position())), ship(server).getTransform().getPositionInWorld().distance(end)});
					if (result == null) { break; }
					samples++;
					maxDistance = Math.max(maxDistance, result[0]);
					endDistance = result[1];
					if (i > 5) { clientDistance = Math.max(clientDistance, clientDistance(ctx, path)); }
					if (i == 40) { ctx.takeScreenshot("ship"); }
				}
				System.out.println("VS: run " + run + ", actor away from its place " + maxDistance + ", for players " + clientDistance + ", ship away from the end " + endDistance);
				check(samples > 50, "actor should be playing, seen only for " + samples + " ticks");
				check(maxDistance < 0.3, "actor should stay at its place, was " + maxDistance + " away");
				check(clientDistance < 0.5, "players should see it there too, was " + clientDistance + " away");
				check(endDistance < 0.5, "ship should move like in the recording, is " + endDistance + " away");
				command(ctx, world, "mocap playback stop_all");
				ctx.waitTicks(3);
			}

			// only the actor is played, the ship is somewhere else and stays there
			command(ctx, world, "mocap settings addons valkyrien_skies replay_ships false");
			Vector3d other = new Vector3d(start).add(0.0, 6.0, 15.0);
			for (int i = 0; i < 10; i++) { hold(world, other, 0); ctx.waitTick(); }
			command(ctx, world, "mocap playback start ship");
			double moved = 0.0, away = 0.0;
			int seen = 0;
			for (int i = 0; i < 60; i++)
			{
				hold(world, other, 0);
				ctx.waitTick();
				double[] result = world.getServer().computeOnServer((server) -> actor(server) == null ? null
						: new double[] {ship(server).getTransform().getPositionInWorld().distance(other), distanceToPath(path, local(server, actor(server).position()))});
				if (result == null) { break; }
				seen++;
				if (seen < 3) { continue; }
				moved = Math.max(moved, result[0]);
				away = Math.max(away, result[1]);
			}
			System.out.println("VS: without replaying it, moved by " + moved + ", actor away from its place " + away + ", ticks " + seen);
			check(seen > 20, "actor should be playing");
			check(moved < 1.0, "it shouldn't be moved, was moved by " + moved);
			check(away < 0.3, "actor should stay at its place on it, was " + away + " away");
			command(ctx, world, "mocap playback stop_all");
			command(ctx, world, "mocap settings addons valkyrien_skies replay_ships true");
			ctx.waitTicks(3);

			// without the ship actors play where they were recorded
			world.getServer().runOnServer((server) -> ShipAssembler.INSTANCE.deleteShip(player(server).serverLevel(), ship(server), true, false));
			ctx.waitTicks(5);
			command(ctx, world, "mocap playback start ship");
			ctx.waitTicks(20);
			check(world.getServer().computeOnServer((server) -> actor(server) != null), "actor should also play without the ship");
			command(ctx, world, "mocap playback stop_all");
		}
		System.out.println("VS: test passed");
	}

	/** Moves the ship to where it should be at this tick, without gravity. */
	private void hold(TestSingleplayerContext world, Vector3d start, int tick)
	{
		world.getServer().runOnServer((server) ->
		{
			var data = ValkyrienSkiesMod.getVsCore().newShipTeleportData(new Vector3d(start).add(tick * SPEED, 0.0, 0.0), new Quaterniond().rotateY(tick * TURN),
					new Vector3d(), new Vector3d(), VSGameUtilsKt.getDimensionId(player(server).serverLevel()), null, null);
			VSGameUtilsKt.getShipObjectWorld(player(server).serverLevel()).teleportShip(ship(server), data);
		});
	}

	private ServerShip ship(MinecraftServer server)
	{
		return VSGameUtilsKt.getShipObjectWorld(player(server).serverLevel()).getAllShips().getById(ship);
	}

	private Vec3 local(MinecraftServer server, Vec3 pos)
	{
		Vector3d local = ship(server).getWorldToShip().transformPosition(new Vector3d(pos.x, pos.y, pos.z));
		return new Vec3(local.x, local.y, local.z);
	}

	private static double distance(org.joml.Matrix4dc worldToShip, Vec3 pos, Vec3 local)
	{
		return worldToShip.transformPosition(new Vector3d(pos.x, pos.y, pos.z)).distance(local.x, local.y, local.z);
	}

	private static void printDisconnect(ClientGameTestContext ctx)
	{
		ctx.runOnClient((minecraft) ->
		{
			if (!(minecraft.screen instanceof net.minecraft.client.gui.screens.DisconnectedScreen screen)) { return; }
			for (var field : screen.getClass().getDeclaredFields())
			{
				if (!net.minecraft.network.chat.Component.class.isAssignableFrom(field.getType())) { continue; }
				field.setAccessible(true);
				try { System.out.println("VS: disconnected, " + ((net.minecraft.network.chat.Component)field.get(screen)).getString()); }
				catch (IllegalAccessException ignored) {}
			}
		});
	}

	/** How far players see the actor from its place, 0 if it's already gone. */
	private double clientDistance(ClientGameTestContext ctx, java.util.List<Vec3> path)
	{
		return ctx.computeOnClient((minecraft) -> minecraft.level.players().stream().filter((p) -> p != minecraft.player)
				.mapToDouble((p) -> path.stream().mapToDouble((l) -> distance(VSGameUtilsKt.getShipObjectWorld(minecraft.level).getAllShips().getById(ship).getWorldToShip(), p.position(), l)).min().orElse(100.0)).findFirst().orElse(0.0));
	}

	/** Players slide on the deck a bit while recording. */
	private static double distanceToPath(java.util.List<Vec3> path, Vec3 pos)
	{
		return path.stream().mapToDouble((p) -> p.distanceTo(pos)).min().orElse(100.0);
	}

	private static ServerPlayer player(MinecraftServer server)
	{
		return server.getPlayerList().getPlayers().get(0);
	}

	private static ServerPlayer actor(MinecraftServer server)
	{
		return player(server).serverLevel().players().stream().filter((p) -> p != player(server)).findFirst().orElse(null);
	}

	private static void command(ClientGameTestContext ctx, TestSingleplayerContext world, String command)
	{
		world.getServer().runOnServer((server) -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "execute as @a[limit=1] at @s run " + command));
		ctx.waitTick();
	}

	private static void check(boolean condition, String message)
	{
		if (!condition) { throw new AssertionError("VS FAILED: " + message); }
	}
}
