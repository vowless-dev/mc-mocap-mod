package net.vowless.mocapcarryon.test;

//? if >=1.21.4 {
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
//?} elif <1.21.4 {
/*import net.vowless.mocapcarryon.test.harness.FabricClientGameTest;
import net.vowless.mocapcarryon.test.harness.ClientGameTestContext;
import net.vowless.mocapcarryon.test.harness.TestSingleplayerContext;
*///?}
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import tschipp.carryon.common.carry.CarryOnDataManager;

/** Picks up a chest with items, carries it and places it somewhere else, using real key presses. */
public class CarryOnTest implements FabricClientGameTest
{
	private BlockPos start;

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
			start = world.getServer().computeOnServer((server) -> player(server).blockPosition());
			BlockPos oldPos = start.offset(0, 0, 2);
			command(ctx, world, "gamemode survival @s");
			command(ctx, world, "mocap settings recording start_instantly true");
			world.getServer().runOnServer((server) ->
			{
				player(server).level().setBlockAndUpdate(oldPos, Blocks.CHEST.defaultBlockState());
				((Container)player(server).level().getBlockEntity(oldPos)).setItem(0, new ItemStack(Items.DIAMOND, 5));
			});
			look(ctx, world, 0.0, 25.0f);
			ctx.waitTicks(60); // clients need to receive the chest

			command(ctx, world, "mocap recording start");
			ctx.waitTicks(10);
			use(ctx);
			System.out.println("CO: carried while recording " + carried(world, false));
			check(carried(world, false).contains("chest"), "player should carry the chest");
			ctx.waitTicks(20);
			look(ctx, world, 5.0, 40.0f);
			ctx.waitTicks(10);
			use(ctx);
			check(carried(world, false).isEmpty(), "player should place the chest, still carries " + carried(world, false));
			ctx.waitTicks(10);
			BlockPos newPos = world.getServer().computeOnServer((server) -> BlockPos.betweenClosedStream(start.offset(-3, -1, 3), start.offset(3, 2, 10))
					.filter((p) -> player(server).level().getBlockState(p).is(Blocks.CHEST)).map(BlockPos::immutable).findFirst().orElse(null));
			check(newPos != null, "chest should be placed while recording");
			command(ctx, world, "mocap recording stop");
			command(ctx, world, "mocap recording save carry");

			for (int i = 0; i < 2; i++)
			{
				command(ctx, world, "mocap playback start carry");
				check(diamonds(world, oldPos) == 5, "chest should be back with its items, got " + diamonds(world, oldPos));
				check(diamonds(world, newPos) == -1, "placed chest should be gone at first, run " + i + ", new " + newPos + " old " + oldPos + " has " + diamonds(world, newPos));
				ctx.waitTicks(22);
				String visible = ctx.computeOnClient((minecraft) -> minecraft.level.players().stream().filter((p) -> p != minecraft.player)
						.map((p) -> CarryOnDataManager.getCarryData(p).getNbt().toString()).findFirst().orElse("no actor"));
				System.out.println("CO: actor carries " + carried(world, true) + ", players see " + visible + ", old chest " + diamonds(world, oldPos));
				check(visible.contains("chest"), "players should see the actor carrying the chest, got " + visible);
				check(diamonds(world, oldPos) == -1, "chest should be picked up in playback");
				check(itemsOnGround(world) == 0, "nothing should be dropped, got " + itemsOnGround(world));
				ctx.takeScreenshot("carry_on");
				ctx.waitTicks(40);
				System.out.println("CO: placed chest has " + diamonds(world, newPos) + " diamonds, actor carries '" + carried(world, true) + "'");
				check(diamonds(world, newPos) == 5, "chest should be placed with its items, got " + diamonds(world, newPos));
				check(carried(world, true).isEmpty(), "actor shouldn't carry the chest anymore");
				command(ctx, world, "mocap playback stop_all");
				ctx.waitTicks(3);
			}
			check(carried(world, false).isEmpty(), "real player shouldn't carry anything");
		}
		System.out.println("CO: test passed");
	}

	private static tschipp.carryon.common.carry.CarryOnData serverData(net.minecraft.client.Minecraft minecraft)
	{
		return CarryOnDataManager.getCarryData(player(minecraft.getSingleplayerServer()));
	}

	/** Packets may take longer on a slow computer. */
	private static void waitForServer(ClientGameTestContext ctx, java.util.function.Predicate<tschipp.carryon.common.carry.CarryOnData> condition)
	{
		ctx.waitFor((minecraft) -> condition.test(serverData(minecraft)), 100);
	}

	/** Sneaking and right-clicking with empty hands. */
	private static void use(ClientGameTestContext ctx)
	{
		// sneaking is used if it isn't bound
		boolean separateKey = ctx.computeOnClient((minecraft) -> !tschipp.carryon.client.keybinds.CarryOnKeybinds.carryKey.isUnbound());
		ctx.getInput().holdKey((options) -> options.keyShift);
		if (separateKey) { ctx.getInput().holdKey((options) -> tschipp.carryon.client.keybinds.CarryOnKeybinds.carryKey); }
		boolean carried = ctx.computeOnClient((minecraft) -> serverData(minecraft).isCarrying());
		waitForServer(ctx, (data) -> data.isKeyPressed());
		ctx.waitTicks(4);
		ctx.getInput().pressKey((options) -> options.keyUse);
		waitForServer(ctx, (data) -> data.isCarrying() != carried);
		ctx.getInput().releaseKey((options) -> options.keyShift);
		if (separateKey) { ctx.getInput().releaseKey((options) -> tschipp.carryon.client.keybinds.CarryOnKeybinds.carryKey); }
		ctx.waitTicks(2);
	}

	private void look(ClientGameTestContext ctx, TestSingleplayerContext world, double z, float pitch)
	{
		command(ctx, world, String.format(java.util.Locale.ROOT, "tp @s %.1f %d %.1f 0 %.1f", start.getX() + 0.5, start.getY(), start.getZ() + 0.5 + z, pitch));
	}

	private static String carried(TestSingleplayerContext world, boolean actor)
	{
		return world.getServer().computeOnServer((server) ->
		{
			ServerPlayer real = player(server);
			Player player = actor ? real.level().players().stream().filter((p) -> p != real).findFirst().orElse(null) : real;
			return player == null || !CarryOnDataManager.getCarryData(player).isCarrying() ? "" : CarryOnDataManager.getCarryData(player).getNbt().toString();
		});
	}

	private static long itemsOnGround(TestSingleplayerContext world)
	{
		return world.getServer().computeOnServer((server) -> (long)player(server).level().getEntities(player(server),
				player(server).getBoundingBox().inflate(20.0), (e) -> e instanceof net.minecraft.world.entity.item.ItemEntity).size());
	}

	/** Returns -1 if there is no chest. */
	private static int diamonds(TestSingleplayerContext world, BlockPos pos)
	{
		return world.getServer().computeOnServer((server) -> player(server).level().getBlockEntity(pos) instanceof Container c ? c.countItem(Items.DIAMOND) : -1);
	}

	private static ServerPlayer player(MinecraftServer server)
	{
		return server.getPlayerList().getPlayers().get(0);
	}

	private static void command(ClientGameTestContext ctx, TestSingleplayerContext world, String command)
	{
		//? if >=1.21.4 {
		world.getServer().runCommand("execute as @a[limit=1] at @s run " + command);
		//?} elif <1.21.4 {
		/*world.getServer().runOnServer((server) -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "execute as @a[limit=1] at @s run " + command));
		*///?}
		ctx.waitTick();
	}

	private static void check(boolean condition, String message)
	{
		if (!condition) { throw new AssertionError("CO FAILED: " + message); }
	}
}
