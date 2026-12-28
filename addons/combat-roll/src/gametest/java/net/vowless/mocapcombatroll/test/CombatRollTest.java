package net.vowless.mocapcombatroll.test;

//? if >=1.21.4 {
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
//?} elif <1.21.4 {
/*import net.vowless.mocapcombatroll.test.harness.FabricClientGameTest;
import net.vowless.mocapcombatroll.test.harness.ClientGameTestContext;
import net.vowless.mocapcombatroll.test.harness.TestSingleplayerContext;
*///?}
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Rolls with a real key press while recording and checks if the roll is played for the actor. */
public class CombatRollTest implements FabricClientGameTest
{
	public static final List<Integer> rolling = new CopyOnWriteArrayList<>(); // IDs of players, filled by a mixin

	@Override public void runTest(ClientGameTestContext ctx)
	{
		ctx.runOnClient((minecraft) -> minecraft.options.pauseOnLostFocus = false);
		try (TestSingleplayerContext world = ctx.worldBuilder().adjustSettings((state) -> state.setAllowCommands(true)).create())
		{
			//? if >=26.2 {
			world.getConnection().waitForChunksRender();
			//?} elif <1.21.4 {
			/*ctx.waitTicks(100);
			*///?} elif >=1.21.4 && <26.1 {
			/*world.getClientWorld().waitForChunksRender();
			*///?} elif =26.1 {
			/*world.getClientLevel().waitForChunksRender();
			*///?}
			command(ctx, world, "gamemode survival @s");
			command(ctx, world, "mocap settings recording start_instantly true");
			ctx.waitTicks(60);

			command(ctx, world, "mocap recording start");
			ctx.waitTicks(10);
			double before = z(world);
			//? if >=1.21.4 {
			ctx.getInput().holdKey((options) -> options.keyUp);
			ctx.waitTicks(5);
			ctx.getInput().holdKeyFor((options) -> net.combat_roll.client.Keybindings.roll, 4);
			//?} elif <1.21.1 {
						/*ctx.waitTicks(5);
			ctx.getInput().holdKeyFor((options) -> net.combatroll.client.Keybindings.roll, 4);
			*///?} elif =1.21.1 {
						/*ctx.waitTicks(5);
			ctx.getInput().holdKeyFor((options) -> net.combat_roll.client.Keybindings.roll, 4);
			*///?}
			ctx.waitTicks(20);
			//? if >=1.21.4 {
			ctx.getInput().releaseKey((options) -> options.keyUp);
			ctx.waitTicks(10);
			//?} elif <1.21.4 {
						/*ctx.waitTicks(10);
			*///?}
			System.out.println("CR: moved while recording " + (z(world) - before));
			command(ctx, world, "mocap recording stop");
			command(ctx, world, "mocap recording save roll");
			ctx.waitTicks(5);

			rolling.clear();
			command(ctx, world, "mocap playback start roll");
			ctx.waitTicks(45);
			int realId = world.getServer().computeOnServer((server) -> player(server).getId());
			System.out.println("CR: rolling players " + rolling + ", real player is " + realId);
			check(rolling.size() == 1 && rolling.get(0) != realId, "actor should roll once, got " + rolling);
		}
		System.out.println("CR: test passed");
	}

	private static double z(TestSingleplayerContext world)
	{
		return world.getServer().computeOnServer((server) -> player(server).position().length());
	}

	private static ServerPlayer player(net.minecraft.server.MinecraftServer server)
	{
		return server.getPlayerList().getPlayers().get(0);
	}

	private static void command(ClientGameTestContext ctx, TestSingleplayerContext world, String command)
	{
		//? if >=1.21.4 {
		world.getServer().runCommand("execute as @a[limit=1] at @s run " + command);
		//?} elif <1.21.4 {
		/*world.getServer().runOnServer((server) -> server.getCommands().performPrefixedCommand(
				server.createCommandSourceStack(), "execute as @a[limit=1] at @s run " + command));
		*///?}
		ctx.waitTick();
	}

	private static void check(boolean condition, String message)
	{
		if (!condition) { throw new AssertionError("CR FAILED: " + message); }
	}
}
