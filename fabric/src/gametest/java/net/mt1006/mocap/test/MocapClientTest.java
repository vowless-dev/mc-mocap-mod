package net.mt1006.mocap.test;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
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
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MocapClientTest implements FabricClientGameTest
{
	private ClientGameTestContext ctx;
	private TestSingleplayerContext world;

	@Override public void runTest(ClientGameTestContext context)
	{
		ctx = context;
		try (TestSingleplayerContext singleplayer = context.worldBuilder().adjustSettings((state) -> state.setAllowCommands(true)).create())
		{
			world = singleplayer;
			singleplayer.getConnection().waitForChunksRender();
			command("gamemode creative @a");
			command("time set noon");

			testRecordingAndPlayback();
			testDoubleBlocks();
			testPlacingBed();
			testTrimAndSpeed();
			testStartAtAndPreview();
			testKnockbackAndDrops();
			testPov();
			testSkinFromFile();
			testSettingsFile();
			testGui();
		}
	}

	private void testRecordingAndPlayback()
	{
		command("mocap settings recording start_instantly true");
		command("mocap recording start");
		ctx.getInput().holdKeyFor(options -> options.keyUp, 20);
		ctx.getInput().pressKey(options -> options.keyAttack);
		ctx.waitTicks(5);
		command("mocap recording stop");
		command("mocap recording save walk");

		command("mocap playback start walk");
		ctx.waitTicks(10);
		check(fakePlayers().size() == 1, "one actor should be playing, got " + fakePlayers().size());
		ctx.takeScreenshot("playback");
		ctx.waitTicks(40);
		check(fakePlayers().isEmpty(), "actor should be gone after playback");
	}

	private void testDoubleBlocks()
	{
		BlockPos pos = server((server) -> player(server).blockPosition().offset(2, 0, 0));
		BlockState door = Blocks.OAK_DOOR.defaultBlockState();
		run((server) ->
		{
			player(server).level().setBlock(pos, door, 2);
			player(server).level().setBlock(pos.above(), door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), 2);
		});

		command("mocap recording start");
		ctx.waitTicks(20);
		run((server) -> player(server).gameMode.destroyBlock(pos));
		ctx.waitTicks(10);
		command("mocap recording stop");
		command("mocap recording save door");
		check(server((server) -> player(server).level().getBlockState(pos.above()).isAir()), "door should be broken while recording");

		command("mocap playback start door");
		ctx.waitTicks(5);
		check(server((server) -> player(server).level().getBlockState(pos).is(Blocks.OAK_DOOR)), "lower half should be restored");
		check(server((server) -> player(server).level().getBlockState(pos.above()).is(Blocks.OAK_DOOR)), "upper half should be restored");
		ctx.waitTicks(40);
		check(server((server) -> player(server).level().getBlockState(pos.above()).isAir()), "door should be broken again");
	}

	private void testPlacingBed()
	{
		Item bed = BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace("red_bed"));
		BlockPos pos = server((server) -> player(server).blockPosition().offset(-3, 0, 0));
		command("mocap recording start");
		ctx.waitTicks(5);
		run((server) ->
		{
			ItemStack itemStack = new ItemStack(bed);
			player(server).setItemInHand(InteractionHand.MAIN_HAND, itemStack);
			player(server).gameMode.useItemOn(player(server), player(server).level(), itemStack, InteractionHand.MAIN_HAND,
					new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos.below(), false));
			player(server).setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		});
		ctx.waitTicks(10);
		command("mocap recording stop");
		command("mocap recording save bed");
		check(countBedBlocks(pos) == 2, "bed should be placed while recording");

		command("mocap playback start bed");
		check(countBedBlocks(pos) == 0, "bed should disappear on playback start");
		ctx.waitTicks(30);
		check(countBedBlocks(pos) == 2, "both halves of the bed should be placed, got " + countBedBlocks(pos));
	}

	private long countBedBlocks(BlockPos pos)
	{
		return server((server) -> BlockPos.betweenClosedStream(pos.offset(-1, 0, -1), pos.offset(1, 0, 1))
				.filter((p) -> player(server).level().getBlockState(p).getBlock() instanceof BedBlock).count());
	}

	private void testTrimAndSpeed()
	{
		long length = length("walk");
		command("mocap recordings trim walk walk_trimmed 5t 15t");
		check(length("walk_trimmed") == 10, "trimmed recording should have 10 ticks, got " + length("walk_trimmed") + " of " + length);

		Vec3 expected = positionAtTick("walk", 8), actual = positionAtTick("walk_trimmed", 3);
		check(expected.distanceTo(actual) < 0.01, "trimmed recording should follow the same path: " + expected + " / " + actual);

		command("mocap recordings trim door door_trimmed 1s");
		check(length("door_trimmed") == length("door") - 20, "wrong length after trimming to the end");

		command("mocap playback modifiers set time speed 2.0");
		command("mocap playback start walk");
		ctx.waitTicks(4);
		int tick = server((server) -> PlaybackManager.playbacks.iterator().next().getCurrentTick());
		check(tick >= 8 && tick <= 14, "playback should be 2 times faster, tick " + tick);
		ctx.waitTicks(20);
		check(fakePlayers().isEmpty(), "fast playback should be finished");
		command("mocap playback modifiers reset");
	}

	private void testStartAtAndPreview()
	{
		Vec3 pos = server((server) -> player(server).position().add(3.5, 0.0, 3.25));
		command(String.format(Locale.ROOT, "mocap playback start_at walk %f %f %f", pos.x, pos.y, pos.z));
		check(fakePlayers().get(0).position().distanceTo(pos) < 1.0, "actor should start at the given position");
		command("mocap playback stop_all");
		ctx.waitTicks(3);

		command("mocap playback preview walk");
		Vec3 start = fakePlayers().get(0).position();
		ctx.waitTicks(15);
		check(fakePlayers().get(0).position().equals(start), "actor shouldn't move in preview");
		command("mocap playback stop_all");
		ctx.waitTicks(3);

		command("mocap scenes add crowd");
		command("mocap scenes add_to crowd walk");
		command("mocap scenes add_to crowd walk 1.5 Alex");
		command("mocap playback preview .crowd");
		check(fakePlayers().size() == 2, "both actors should be visible in preview");
		check(fakePlayers().stream().allMatch((p) -> p.position().distanceTo(start) < 1.0), "delayed actors should be on their start positions");
		command("mocap playback stop_all");
		ctx.waitTicks(3);
	}

	private void testKnockbackAndDrops()
	{
		run((server) -> player(server).setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND, 5)));
		command("mocap recording start");
		ctx.waitTicks(80);
		command("mocap recording stop");
		command("mocap recording save stand");
		run((server) -> player(server).setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY));

		command("mocap settings playback invulnerable_playback false");
		Vec3 start = hitActor();
		check(fakePlayers().get(0).position().distanceTo(start) < 0.01, "actor shouldn't have knockback by default");
		command("mocap playback stop_all");
		ctx.waitTicks(3);

		command("mocap settings playback knockback true");
		start = hitActor();
		double distance = fakePlayers().get(0).position().distanceTo(start);
		check(distance > 0.5 && distance < 6.0, "actor should be knocked back, distance: " + distance);
		ctx.waitTicks(45);
		distance = fakePlayers().get(0).position().distanceTo(start);
		check(distance < 0.05, "actor should return to its path, distance: " + distance);
		command("mocap playback stop_all");
		ctx.waitTicks(3);

		command("mocap settings playback drop_items_on_death true");
		command("mocap playback start stand");
		ctx.waitTicks(5);
		run((server) -> actor(server).hurtServer(player(server).level(), player(server).damageSources().playerAttack(player(server)), 100.0f));
		ctx.waitTicks(3);
		int dropped = server((server) -> player(server).level().getEntitiesOfClass(ItemEntity.class, player(server).getBoundingBox().inflate(10.0))
				.stream().filter((e) -> e.getItem().is(Items.DIAMOND)).mapToInt((e) -> e.getItem().getCount()).sum()
				+ player(server).getInventory().countItem(Items.DIAMOND));
		check(dropped == 5, "actor should drop 5 diamonds, got " + dropped);
		ctx.waitTicks(30);
		check(fakePlayers().isEmpty(), "killed actor should disappear");

		command("mocap settings playback drop_items_on_death false");
		command("mocap settings playback knockback false");
		command("mocap settings playback invulnerable_playback true");
	}

	private Vec3 hitActor()
	{
		command("mocap playback start stand");
		ctx.waitTicks(5);
		return server((server) ->
		{
			FakePlayer actor = actor(server);
			Vec3 pos = actor.position();
			player(server).teleportTo(pos.x + 2.0, pos.y, pos.z);
			actor.hurtServer(player(server).level(), player(server).damageSources().playerAttack(player(server)), 1.0f);
			return pos;
		}, 8);
	}

	private void testPov()
	{
		Vec3 pos = server((server) -> player(server).position());
		command("mocap playback start walk");
		String id = server((server) -> PlaybackManager.playbacks.iterator().next().getId());
		command("mocap playback pov start " + id);
		ctx.waitTicks(4);
		check(server((server) -> player(server).isSpectator() && player(server).getCamera() instanceof FakePlayer), "player should watch the actor");
		ctx.waitTicks(40);
		check(server((server) -> player(server).isCreative() && player(server).getCamera() == player(server)), "game mode should be restored");
		check(server((server) -> player(server).position()).distanceTo(pos) < 0.5, "player should return to its position");
	}

	private void testSkinFromFile()
	{
		run((server) ->
		{
			BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
			for (int i = 0; i < 64 * 64; i++) { image.setRGB(i % 64, i / 64, 0xFFFF00FF); }
			ImageIO.write(image, "png", new File(Files.skinDirectory, "test.png"));
		});

		Vec3 pos = server((server) -> player(server).position().add(0.0, 0.0, 3.0));
		run((server) -> player(server).teleportTo(player(server).level(), pos.x, pos.y, pos.z - 3.0, Set.of(), 0.0f, 0.0f, false));
		command("mocap playback modifiers set player_skin from_file test.png");
		command(String.format(Locale.ROOT, "mocap playback start_at stand %f %f %f", pos.x, pos.y, pos.z));
		ctx.waitTicks(20);
		ctx.runOnClient((minecraft) -> minecraft.gui.hud.getChat().clearMessages(false));
		ctx.takeScreenshot("skin_from_file");
		command("mocap playback modifiers reset");
		command("mocap playback stop_all");
		ctx.waitTicks(3);
	}

	private void testSettingsFile()
	{
		command("mocap settings recording track_entities @vehicles;minecraft:cow");
		run((server) ->
		{
			Settings.unload();
			Settings.load();
		});
		String value = server((server) -> Settings.getField("track_entities").valToString());
		check(value.equals("@vehicles;minecraft:cow"), "entity filter should be saved to file, got " + value);
	}

	private void testGui()
	{
		ctx.getInput().pressKey(InputConstants.KEY_M);
		ctx.waitForScreen(MocapScreen.class);
		ctx.waitTicks(10);
		ctx.takeScreenshot("gui_record");

		ctx.clickScreenButton("mocap.gui.record.start");
		ctx.waitTicks(20);
		ctx.takeScreenshot("gui_recording");
		ctx.clickScreenButton("mocap.gui.record.stop");
		ctx.waitTicks(10);
		ctx.getInput().typeChars("from_gui");
		ctx.takeScreenshot("gui_save");
		ctx.clickScreenButton("mocap.gui.record.save");
		ctx.waitTicks(10);
		check(server((server) -> RecordingFiles.list().contains("from_gui")), "recording should be saved with GUI");

		ctx.clickScreenButton("mocap.gui.tab.recordings");
		ctx.waitTicks(10);
		ctx.takeScreenshot("gui_recordings");
		ctx.clickScreenButton("mocap.gui.preview");
		ctx.waitTicks(10);
		check(fakePlayers().size() == 1, "preview button should work");

		ctx.clickScreenButton("mocap.gui.tab.playing");
		ctx.waitTicks(10);
		ctx.takeScreenshot("gui_playing");
		ctx.clickScreenButton("mocap.gui.playing.stop_all");
		ctx.waitTicks(10);
		check(fakePlayers().isEmpty(), "stop all button should work");

		ctx.clickScreenButton("mocap.gui.tab.scenes");
		ctx.waitTicks(10);
		clickAt(0.2, 41);
		ctx.waitTicks(5);
		clickAt(0.2, 150);
		ctx.waitTicks(5);
		ctx.takeScreenshot("gui_scenes");
		command("mocap scenes modify .crowd 002-walk time speed 2.0");
		ctx.clickScreenButton("mocap.gui.element.remove");
		ctx.waitTicks(10);
		check(server((server) ->
		{
			SceneData data = new SceneData();
			return data.load(CommandOutput.LOGS, SceneFile.get(CommandOutput.LOGS, "crowd")) && data.elements.size() == 1
					&& data.elements.get(0).getModifiers().getTimeModifiers().getSpeed() == 1.0;
		}), "selected scene element should be removed");

		ctx.clickScreenButton("mocap.gui.tab.settings");
		ctx.waitTicks(10);
		ctx.takeScreenshot("gui_settings");
		ctx.clickScreenButton("gui.done");
	}

	/** Position is relative in x and in GUI pixels in y. */
	private void clickAt(double x, double y)
	{
		double[] pos = ctx.computeOnClient((minecraft) -> new double[] {x * minecraft.getWindow().getWidth(), y * minecraft.getWindow().getGuiScale()});
		ctx.getInput().setCursorPos(pos[0], pos[1]);
		ctx.getInput().pressMouse(1);
	}

	private long length(String name)
	{
		return server((server) -> load(name).tickCount);
	}

	private static RecordingData load(String name)
	{
		RecordingData data = new RecordingData();
		check(data.load(CommandOutput.LOGS, RecordingFile.get(CommandOutput.LOGS, name)), "recording should exist: " + name);
		return data;
	}

	private Vec3 positionAtTick(String name, int tick)
	{
		RecordingData data = server((server) -> load(name));
		Vec3 pos = data.startPos;
		int currentTick = 0;
		for (MocapAction action : data.actions)
		{
			if (action instanceof MocapTickAction tickAction) { currentTick += tickAction.getTickCount(); }
			if (currentTick > tick) { break; }
			if (action instanceof Movement movement) { pos = movement.getNewPosition(data.startPos, pos); }
		}
		return pos;
	}

	private static FakePlayer actor(MinecraftServer server)
	{
		return (FakePlayer)player(server).level().players().stream().filter((p) -> p instanceof FakePlayer).findFirst().orElseThrow();
	}

	private void command(String command)
	{
		run((server) -> server.getCommands().performPrefixedCommand(player(server).createCommandSourceStack()
				.withPermission(net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS), command));
		ctx.waitTick();
	}

	private List<FakePlayer> fakePlayers()
	{
		return server((server) -> player(server).level().players().stream()
				.filter((p) -> p instanceof FakePlayer).map((p) -> (FakePlayer)p).toList());
	}

	private static ServerPlayer player(MinecraftServer server)
	{
		return server.getPlayerList().getPlayers().get(0);
	}

	private interface ServerFunction<T> { T apply(MinecraftServer server); }
	private interface ServerAction { void accept(MinecraftServer server) throws IOException; }

	private <T> T server(ServerFunction<T> function, int ticksAfter)
	{
		T value = server(function);
		ctx.waitTicks(ticksAfter);
		return value;
	}

	private <T> T server(ServerFunction<T> function)
	{
		return world.getServer().computeOnServer(function::apply);
	}

	private void run(ServerAction action)
	{
		world.getServer().runOnServer((server) ->
		{
			try { action.accept(server); }
			catch (IOException e) { throw new RuntimeException(e); }
		});
	}

	private static void check(boolean condition, String message)
	{
		if (!condition) { throw new AssertionError(message + " (active playbacks: " + PlaybackManager.playbacks.size() + ")"); }
	}
}
