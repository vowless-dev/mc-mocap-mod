package net.vowless.mocapbettercombat.test;

//? if >=1.21.4 {
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
//?} elif <1.21.4 {
/*import net.vowless.mocapbettercombat.test.harness.FabricClientGameTest;
import net.vowless.mocapbettercombat.test.harness.ClientGameTestContext;
import net.vowless.mocapbettercombat.test.harness.TestSingleplayerContext;
*///?}
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Attacks with a real key press while recording and checks if the same animation is played for the actor. */
public class BetterCombatTest implements FabricClientGameTest
{
	public record Played(int entityId, String animation, String hand, float length) {}
	public static final List<Played> played = new CopyOnWriteArrayList<>(); // filled by a mixin
	//? if =1.20.2 {
	/*public static final List<Played> received = new CopyOnWriteArrayList<>(); // same, but on the server
	*///?}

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
			world.getServer().runOnServer((server) -> player(server).setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD)));
			command(ctx, world, "mocap settings recording start_instantly true");
			ctx.waitTicks(40);
			played.clear();
			//? if =1.20.2 {
			/*received.clear();
			*///?}

			command(ctx, world, "mocap recording start");
			ctx.waitTicks(10);
			for (int i = 0; i < 3; i++)
			{
				ctx.getInput().pressKey((options) -> options.keyAttack);
				ctx.waitTicks(25);
			}
			command(ctx, world, "mocap recording stop");
			command(ctx, world, "mocap recording save attacks");
			ctx.waitTicks(5);
			//? if <1.20.2 || >=1.20.4 {
			List<Played> recorded = List.copyOf(played);
			//?} elif =1.20.2 {
			/*List<Played> recorded = List.copyOf(received);
			*///?}
			System.out.println("BC: sent while recording " + recorded);
			check(!recorded.isEmpty(), "Better Combat should send animations while recording");

			played.clear();
			command(ctx, world, "mocap playback start attacks");
			ctx.waitTicks(95);
			List<Played> replayed = List.copyOf(played);
			System.out.println("BC: played for the actor " + replayed);
			int realId = world.getServer().computeOnServer((server) -> player(server).getId());
			check(replayed.stream().noneMatch((p) -> p.entityId == realId), "animations shouldn't be played for the real player");
			check(replayed.stream().map(BetterCombatTest::withoutId).toList().equals(recorded.stream().map(BetterCombatTest::withoutId).toList()),
					"actor should play the same animations, got " + replayed);
			ctx.takeScreenshot("better_combat");
		}
		System.out.println("BC: test passed");
	}

	private static String withoutId(Played p)
	{
		return p.animation + "/" + p.hand + "/" + p.length;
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
		if (!condition) { throw new AssertionError("BC FAILED: " + message); }
	}
}
