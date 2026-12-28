package net.mt1006.mocap.test;

//? if >=1.21.4 {
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
//?} elif <1.21.4 {
/*import net.mt1006.mocap.test.harness.FabricClientGameTest;
import net.mt1006.mocap.test.harness.ClientGameTestContext;
import net.mt1006.mocap.test.harness.TestSingleplayerContext;
*///?}
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} elif <1.21.11 {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapTickAction;
import net.mt1006.mocap.api.v1.io.CommandOutput;
import net.mt1006.mocap.gui.MocapScreen;
import net.mt1006.mocap.mocap.actions.Movement;
import net.mt1006.mocap.mocap.files.Files;
import net.mt1006.mocap.mocap.files.RecordingData;
import net.mt1006.mocap.mocap.files.RecordingFiles;
import net.mt1006.mocap.mocap.playing.PlaybackManager;
import net.mt1006.mocap.mocap.files.SceneData;
import net.mt1006.mocap.mocap.playing.playable.RecordingFile;
import net.mt1006.mocap.mocap.playing.playable.SceneFile;
import net.mt1006.mocap.mocap.settings.Settings;
import net.mt1006.mocap.utils.FakePlayer;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Common part of tests, every test class gets its own world. */
abstract class MocapTestBase implements FabricClientGameTest
{
	/** Only tests with names matching this regular expression are executed, useful when working on a specific feature. */
	private static final String FILTER = System.getenv().getOrDefault("MOCAP_TEST", ".*");
	/** With it only one class is executed and the game exits after its last test, because closing a world takes a while. */
	private static final String ONLY_CLASS = System.getenv("MOCAP_TEST_CLASS");
	protected ClientGameTestContext ctx;
	protected TestSingleplayerContext world;
	private final List<String> failures = new ArrayList<>();
	private boolean countingTests = false;
	private int testCount = 0;

	protected abstract void runTests();

	@Override public void runTest(ClientGameTestContext context)
	{
		// creating a world takes a while, so it's skipped if there is nothing to do in it
		if (ONLY_CLASS != null && !ONLY_CLASS.equals(getClass().getSimpleName())) { return; }
		countingTests = true;
		runTests();
		countingTests = false;
		if (testCount == 0) { return; }

		ctx = context;
		ctx.runOnClient((minecraft) ->
		{
			minecraft.options.pauseOnLostFocus = false;
			if (System.getenv("MOCAP_LOW") != null)
			{
				// uses less processor time, nobody watches the tests
				minecraft.options.framerateLimit().set(20);
				minecraft.options.renderDistance().set(4);
				minecraft.options.simulationDistance().set(5);
			}
		});
		try (TestSingleplayerContext singleplayer = context.worldBuilder().adjustSettings((state) -> state.setAllowCommands(true)).create())
		{
			world = singleplayer;
			//? if >=26.2 {
			singleplayer.getConnection().waitForChunksRender();
			//?} elif <26.1 {
			/*singleplayer.getClientWorld().waitForChunksRender();
			*///?} elif =26.1 {
			/*singleplayer.getClientLevel().waitForChunksRender();
			*///?}
			command("gamemode creative @a");
			command("time set noon");
			command("mocap settings recording start_instantly true");
			command("mocap settings recording track_entities @vehicles;@projectiles;@items");
			runTests();
			if (ONLY_CLASS != null)
			{
				System.out.println("TESTS FINISHED: " + testCount + ", failed: " + failures.size());
				System.out.flush();
				Runtime.getRuntime().halt(failures.isEmpty() ? 0 : 1);
			}
			if (!failures.isEmpty()) { throw new AssertionError("Failed tests:\n" + String.join("\n", failures)); }
		}
	}

	protected void test(String name, Runnable test)
	{
		if (!name.matches(FILTER)) { return; }
		if (countingTests)
		{
			testCount++;
			return;
		}
		System.out.println("TEST: " + name);

		try { test.run(); }
		catch (AssertionError e)
		{
			System.out.println("TEST FAILED: " + name + " - " + e.getMessage());
			failures.add(name + ": " + e.getMessage());
		}
		command("mocap playback stop_all");
		ctx.waitTicks(2);
	}

	protected static FakePlayer actor(MinecraftServer server)
	{
		//? if >=1.21.8 {
		return (FakePlayer)player(server).level().players().stream().filter((p) -> p instanceof FakePlayer).findFirst().orElseThrow();
		//?} elif <1.21.8 {
		/*return (FakePlayer)player(server).serverLevel().players().stream().filter((p) -> p instanceof FakePlayer).findFirst().orElseThrow();
		*///?}
	}

	protected void command(String command)
	{
		if (countingTests) { return; }
		//? if <1.21.11 {
		/*boolean valid = server((server) -> !server.getCommands().getDispatcher().parse(command, player(server).createCommandSourceStack()
				.withPermission(4)).getReader().canRead());
		check(valid, "this isn't a valid command in this version: " + command);

		*///?} elif >=1.21.11 && <26.4 {
		/*boolean valid = server((server) -> !server.getCommands().getDispatcher().parse(command, player(server).createCommandSourceStack()
				.withPermission(net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS)).getReader().canRead());
		check(valid, "this isn't a valid command in this version: " + command);

		*///?}
		run((server) -> server.getCommands().performPrefixedCommand(player(server).createCommandSourceStack()
				//? if >=1.21.11 {
				.withPermission(net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS), command));
				//?} elif <1.21.11 {
				/*.withPermission(4), command));
				*///?}
		ctx.waitTick();
	}

	protected List<FakePlayer> fakePlayers()
	{
		//? if >=1.21.8 {
		return server((server) -> player(server).level().players().stream()
		//?} elif <1.21.8 {
		/*return server((server) -> player(server).serverLevel().players().stream()
		*///?}
				.filter((p) -> p instanceof FakePlayer).map((p) -> (FakePlayer)p).toList());
	}

	protected static ServerPlayer player(MinecraftServer server)
	{
		return server.getPlayerList().getPlayers().get(0);
	}

	protected interface ServerFunction<T> { T apply(MinecraftServer server); }
	protected interface ServerAction { void accept(MinecraftServer server) throws IOException; }

	protected <T> T server(ServerFunction<T> function, int ticksAfter)
	{
		T value = server(function);
		ctx.waitTicks(ticksAfter);
		return value;
	}

	protected <T> T server(ServerFunction<T> function)
	{
		return world.getServer().computeOnServer(function::apply);
	}

	protected void run(ServerAction action)
	{
		world.getServer().runOnServer((server) ->
		{
			try { action.accept(server); }
			catch (IOException e) { throw new RuntimeException(e); }
		});
	}

	/** Server may be slower than the client, especially when multiple groups of tests are running at the same time. */
	protected void waitFor(ServerFunction<Boolean> condition)
	{
		for (int i = 0; i < 400 && !server(condition); i++) { ctx.waitTick(); }
	}

	protected static void check(boolean condition, String message)
	{
		if (!condition) { throw new AssertionError(message + " (active playbacks: " + PlaybackManager.playbacks.size() + ")"); }
	}
}
