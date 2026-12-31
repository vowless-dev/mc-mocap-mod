package net.vowless.mocapdoabarrelroll.test;

import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.vowless.mocapdoabarrelroll.test.harness.ClientGameTestContext;
import net.vowless.mocapdoabarrelroll.test.harness.FabricClientGameTest;
import net.vowless.mocapdoabarrelroll.test.harness.TestSingleplayerContext;
import nl.enjarai.doabarrelroll.api.RollEntity;

/** The player rolls a bit more every tick while recording, the actor has to roll the same way and other players have to see it. */
public class DoaBarrelRollTest implements FabricClientGameTest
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
			for (int i = 1; i <= 60; i++)
			{
				float roll = i * 2.0f;
				world.getServer().runOnServer((server) ->
				{
					RollEntity player = (RollEntity)player(server);
					player.doABarrelRoll$setRolling(true);
					player.doABarrelRoll$setRoll(roll);
				});
				ctx.waitTick();
			}
			world.getServer().runOnServer((server) -> ((RollEntity)player(server)).doABarrelRoll$setRolling(false));
			ctx.waitTicks(100);
			command(ctx, world, "mocap recording stop");
			command(ctx, world, "mocap recording save roll");

			for (int i = 0; i < 2; i++)
			{
				command(ctx, world, "execute positioned ~ ~ ~3 run mocap playback start_at roll ~ ~ ~");
				ctx.waitTicks(50);
				float serverRoll = world.getServer().computeOnServer((server) -> ((RollEntity)actor(server)).doABarrelRoll$getRoll());
				boolean serverRolling = world.getServer().computeOnServer((server) -> ((RollEntity)actor(server)).doABarrelRoll$isRolling());
				ctx.waitTicks(2);
				float clientRoll = ctx.computeOnClient((minecraft) -> ((RollEntity)clientActor(minecraft)).doABarrelRoll$getRoll());
				boolean clientRolling = ctx.computeOnClient((minecraft) -> ((RollEntity)clientActor(minecraft)).doABarrelRoll$isRolling());
				System.out.println("ROLL: actor rolling " + serverRolling + " at " + serverRoll + ", seen by the client: " + clientRolling + " at " + clientRoll);
				check(serverRolling && serverRoll > 10.0f && serverRoll < 120.0f, "actor should roll, got " + serverRolling + " " + serverRoll);
				check(clientRolling && clientRoll > 10.0f, "client should see the actor roll, got " + clientRolling + " " + clientRoll);
				ctx.waitTicks(60);
				check(!world.getServer().computeOnServer((server) -> ((RollEntity)actor(server)).doABarrelRoll$isRolling()), "actor should stop rolling");
				command(ctx, world, "mocap playback stop_all");
				ctx.waitTicks(3);
			}
		}
		System.out.println("ROLL: test passed");
	}

	private static Entity clientActor(Minecraft minecraft)
	{
		return minecraft.level.players().stream().filter((p) -> p != minecraft.player).findFirst().orElseThrow(() -> new AssertionError("ROLL FAILED: client sees no actor"));
	}

	private static ServerPlayer actor(MinecraftServer server)
	{
		return player(server).level().players().stream().filter((p) -> p != player(server)).map((p) -> (ServerPlayer)p).findFirst().orElseThrow(() -> new AssertionError("ROLL FAILED: no actor"));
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
		if (!condition) { throw new AssertionError("ROLL FAILED: " + message); }
	}
}
