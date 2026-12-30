package net.vowless.mocappehkui.test;

import net.vowless.mocappehkui.test.harness.ClientGameTestContext;
import net.vowless.mocappehkui.test.harness.FabricClientGameTest;
import net.vowless.mocappehkui.test.harness.TestSingleplayerContext;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import virtuoel.pehkui.api.ScaleData;
import virtuoel.pehkui.api.ScaleType;
import virtuoel.pehkui.api.ScaleTypes;

/** The player gets smaller over 10 ticks and wider at once while recording, actors have to do the same and other players have to see it. */
public class PehkuiTest implements FabricClientGameTest
{
	@Override public void runTest(ClientGameTestContext ctx)
	{
		ctx.runOnClient((minecraft) -> minecraft.options.pauseOnLostFocus = false);
		try (TestSingleplayerContext world = ctx.worldBuilder().adjustSettings((state) -> state.setAllowCommands(true)).create())
		{
			ctx.waitTicks(100);

			command(ctx, world, "mocap settings recording start_instantly true");
			command(ctx, world, "mocap recording start");
			ctx.waitTicks(50); // the client may be behind the server
			world.getServer().runOnServer((server) ->
			{
				ScaleData base = ScaleTypes.BASE.getScaleData(player(server));
				base.setScaleTickDelay(10);
				base.setTargetScale(0.5f);
				ScaleTypes.WIDTH.getScaleData(player(server)).setScale(1.5f);
			});
			ctx.waitTicks(120); // long enough that the actor is still there when it's checked
			command(ctx, world, "mocap recording stop");
			command(ctx, world, "mocap recording save pehkui");
			world.getServer().runOnServer((server) ->
			{
				ScaleTypes.BASE.getScaleData(player(server)).setScale(1.0f);
				ScaleTypes.WIDTH.getScaleData(player(server)).setScale(1.0f);
			});

			for (int i = 0; i < 2; i++)
			{
				command(ctx, world, "execute positioned ~ ~ ~3 run mocap playback start_at pehkui ~ ~ ~");
				ctx.waitTicks(5);
				check(Math.abs(serverScale(world, ScaleTypes.BASE) - 1.0f) < 0.01f, "actor should have normal size at first, got " + serverScale(world, ScaleTypes.BASE));
				ctx.waitTicks(20);
				float middle = serverScale(world, ScaleTypes.BASE);
				System.out.println("PEHKUI: actor while shrinking " + middle);
				ctx.waitTicks(60);
				float base = serverScale(world, ScaleTypes.BASE);
				float width = serverScale(world, ScaleTypes.WIDTH);
				float clientBase = clientScale(ctx, ScaleTypes.BASE);
				float clientWidth = clientScale(ctx, ScaleTypes.WIDTH);
				System.out.println("PEHKUI: actor base " + base + ", width " + width + ", seen by the client: " + clientBase + ", " + clientWidth);
				check(Math.abs(base - 0.5f) < 0.01f, "actor should be half as big, got " + base);
				check(Math.abs(width - 1.5f) < 0.01f, "actor should be wider, got " + width);
				check(Math.abs(clientBase - 0.5f) < 0.01f && Math.abs(clientWidth - 1.5f) < 0.01f, "client should see the size of the actor, got " + clientBase + ", " + clientWidth);
				check(Math.abs(serverScale(world, null) - 1.0f) < 0.01f, "real player should keep normal size");
				ctx.takeScreenshot("pehkui");
				command(ctx, world, "mocap playback stop_all");
				ctx.waitTicks(3);
			}
		}
		System.out.println("PEHKUI: test passed");
	}

	/** Scale of the actor, or of the real player if type is null. */
	private static float serverScale(TestSingleplayerContext world, ScaleType type)
	{
		return world.getServer().computeOnServer((server) -> type != null
				? type.getScaleData(actor(server)).getBaseScale()
				: ScaleTypes.BASE.getScaleData(player(server)).getBaseScale());
	}

	private static float clientScale(ClientGameTestContext ctx, ScaleType type)
	{
		return ctx.computeOnClient((minecraft) ->
		{
			Entity actor = minecraft.level.players().stream().filter((p) -> p != minecraft.player).findFirst().orElseThrow(() -> new AssertionError("PEHKUI FAILED: client sees no actor"));
			return type.getScaleData(actor).getBaseScale();
		});
	}

	private static ServerPlayer actor(MinecraftServer server)
	{
		return player(server).level().players().stream().filter((p) -> p != player(server)).map((p) -> (ServerPlayer)p).findFirst().orElseThrow(() -> new AssertionError("PEHKUI FAILED: no actor"));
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
		if (!condition) { throw new AssertionError("PEHKUI FAILED: " + message); }
	}
}
