package net.vowless.mocapsable.test;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.SubLevelAssemblyHelper;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.BoundingBox3i;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.vowless.mocapsable.test.harness.ClientGameTestContext;
import net.vowless.mocapsable.test.harness.FabricClientGameTest;
import net.vowless.mocapsable.test.harness.TestSingleplayerContext;
import org.joml.Quaterniond;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Moves a structure with the player on it and checks if it moves in the same way in playback, with the actor on it. */
public class SableTest implements FabricClientGameTest
{
	private static final double SPEED = 0.1;
	private static final double TURN = 0.02;
	private UUID structure;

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
				List<BlockPos> blocks = new ArrayList<>();
				BlockPos.betweenClosed(center.offset(-3, 0, -3), center.offset(3, 0, 3)).forEach((pos) -> blocks.add(pos.immutable()));
				blocks.forEach((pos) -> player.serverLevel().setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState()));
				BoundingBox3i bounds = new BoundingBox3i(center.getX() - 3, center.getY(), center.getZ() - 3, center.getX() + 3, center.getY(), center.getZ() + 3);
				structure = SubLevelAssemblyHelper.assembleBlocks(player.serverLevel(), center, blocks, bounds).getUniqueId();
			});
			Vector3d start = world.getServer().computeOnServer((server) -> new Vector3d(sub(server).logicalPose().position()));
			hold(world, start, 0);
			world.getServer().runOnServer((server) -> player(server).teleportTo(start.x + 1.0, start.y + 1.0, start.z));
			for (int i = 0; i < 40; i++) { hold(world, start, 0); ctx.waitTick(); }
			check(world.getServer().computeOnServer((server) -> Sable.HELPER.getTrackingSubLevel(player(server)) != null), "player should stand on the structure");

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
			Vector3d end = world.getServer().computeOnServer((server) -> new Vector3d(sub(server).logicalPose().position()));
			System.out.println("SB: player at the end " + endLocal + ", structure moved by " + end.distance(start));
			check(end.distance(start) > 5.0, "structure should move while recording");
			command(ctx, world, "mocap recording stop");
			command(ctx, world, "mocap recording save ship");

			for (int run = 0; run < 2; run++)
			{
				// it's somewhere else when the playback starts
				for (int i = 0; i < 10; i++) { hold(world, new Vector3d(start).add(0.0, 4.0, 10.0), 0); ctx.waitTick(); }
				int startTick = world.getServer().computeOnServer(MinecraftServer::getTickCount);
				command(ctx, world, "mocap playback start ship");
				ctx.waitTicks(3);
				double startDistance = world.getServer().computeOnServer((server) -> sub(server).logicalPose().position().distance(start));
				int elapsed = world.getServer().computeOnServer(MinecraftServer::getTickCount) - startTick; // it already moves
				check(startDistance < SPEED * elapsed + 0.5, "structure should be back at its start, is " + startDistance + " away");

				java.util.List<String> offsets = new java.util.ArrayList<>();
				java.util.List<Double> seenAt = new java.util.ArrayList<>();
				int samples = 0;
				double maxDistance = 0.0, clientDistance = 0.0, endDistance = 100.0;
				for (int i = 0; i < 600; i++) // until the playback is over
				{
					ctx.waitTick();
					double[] result = world.getServer().computeOnServer((server) -> actor(server) == null ? null
							: new double[] {distanceToPath(path, local(server, actor(server).position())), sub(server).logicalPose().position().distance(end)});
					if (result == null) { break; }
					samples++;
					maxDistance = Math.max(maxDistance, result[0]);
					endDistance = result[1];
					double seen = clientDistance(ctx, path);
					offsets.add(String.format("%.2f", seen));
					if (i > 5) { seenAt.add(seen); }
					if (i > 5) { clientDistance = Math.max(clientDistance, seen); }
					if (i == 40) { ctx.takeScreenshot("ship"); }
				}
				System.out.println("SB: offsets " + offsets);
				System.out.println("SB: run " + run + ", actor away from its place " + maxDistance + ", for players " + clientDistance + ", structure away from the end " + endDistance);
				check(samples > 50, "actor should be playing, seen only for " + samples + " ticks");
				check(maxDistance < 0.3, "actor should stay at its place, was " + maxDistance + " away");
				// the player gets moved back by a block now and then while recording, clients need 2-3 ticks to catch up with that
				seenAt.sort(null);
				double usually = seenAt.get((int)(seenAt.size() * 0.95));
				check(usually < 0.25 && clientDistance < 1.5, "players should see it there too, was usually up to " + usually + " away, at most " + clientDistance);
				check(endDistance < 0.5, "structure should move like in the recording, is " + endDistance + " away");
				command(ctx, world, "mocap playback stop_all");
				ctx.waitTicks(3);
			}

			// only the actor is played, the structure is somewhere else and stays there
			command(ctx, world, "mocap settings addons sable replay_structures false");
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
						: new double[] {sub(server).logicalPose().position().distance(other), distanceToPath(path, local(server, actor(server).position()))});
				if (result == null) { break; }
				seen++;
				if (seen < 3) { continue; }
				moved = Math.max(moved, result[0]);
				away = Math.max(away, result[1]);
			}
			System.out.println("SB: without replaying it, moved by " + moved + ", actor away from its place " + away + ", ticks " + seen);
			check(seen > 20, "actor should be playing");
			check(moved < 1.0, "it shouldn't be moved, was moved by " + moved);
			check(away < 0.3, "actor should stay at its place on it, was " + away + " away");
			command(ctx, world, "mocap playback stop_all");
			command(ctx, world, "mocap settings addons sable replay_structures true");
			ctx.waitTicks(3);

			// without the structure actors play where they were recorded
			world.getServer().runOnServer((server) -> SubLevelContainer.getContainer(player(server).serverLevel())
					.removeSubLevel(sub(server), dev.ryanhcode.sable.sublevel.storage.SubLevelRemovalReason.REMOVED));
			command(ctx, world, "mocap playback start ship");
			ctx.waitTicks(20);
			check(world.getServer().computeOnServer((server) -> actor(server) != null), "actor should also play without the structure");
			command(ctx, world, "mocap playback stop_all");
		}
		System.out.println("SB: test passed");
	}

	/** Moves the structure to where it should be at this tick, without gravity. */
	private void hold(TestSingleplayerContext world, Vector3d start, int tick)
	{
		world.getServer().runOnServer((server) ->
		{
			RigidBodyHandle handle = RigidBodyHandle.of(sub(server));
			handle.teleport(new Vector3d(start).add(tick * SPEED, 0.0, 0.0), new Quaterniond().rotateY(tick * TURN));
			handle.addLinearAndAngularVelocity(handle.getLinearVelocity(new Vector3d()).negate(), handle.getAngularVelocity(new Vector3d()).negate());
		});
	}

	private ServerSubLevel sub(MinecraftServer server)
	{
		return (ServerSubLevel)SubLevelContainer.getContainer(player(server).serverLevel()).getSubLevel(structure);
	}

	private Vec3 local(MinecraftServer server, Vec3 pos)
	{
		return sub(server).logicalPose().transformPositionInverse(pos);
	}

	/** How far players see the actor from its place, 0 if it's already gone. */
	private double clientDistance(ClientGameTestContext ctx, java.util.List<Vec3> path)
	{
		return ctx.computeOnClient((minecraft) -> minecraft.level.players().stream().filter((p) -> p != minecraft.player)
				.mapToDouble((p) -> distanceToLine(path, SubLevelContainer.getContainer(minecraft.level).getSubLevel(structure).logicalPose().transformPositionInverse(p.position()))).findFirst().orElse(0.0));
	}

	/** Clients move entities smoothly from one recorded position to the next one, also when the player was moved back by a block. */
	private static double distanceToLine(java.util.List<Vec3> path, Vec3 pos)
	{
		double min = 100.0;
		for (int i = 1; i < path.size(); i++)
		{
			Vec3 from = path.get(i - 1), line = path.get(i).subtract(from);
			double part = line.lengthSqr() > 0.0 ? Math.clamp(pos.subtract(from).dot(line) / line.lengthSqr(), 0.0, 1.0) : 0.0;
			min = Math.min(min, from.add(line.scale(part)).distanceTo(pos));
		}
		return min;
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
		if (!condition) { throw new AssertionError("SB FAILED: " + message); }
	}
}
