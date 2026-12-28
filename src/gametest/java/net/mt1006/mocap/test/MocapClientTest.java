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
import net.minecraft.client.KeyMapping;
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
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MocapClientTest extends MocapTestBase
{
	@Override protected void runTests()
	{
		test("recordingAndPlayback", this::testRecordingAndPlayback);
		test("doubleBlocks", this::testDoubleBlocks);
		test("placingBed", this::testPlacingBed);
		test("trimAndSpeed", this::testTrimAndSpeed);
		test("startAtAndPreview", this::testStartAtAndPreview);
		test("knockbackAndDrops", this::testKnockbackAndDrops);
		test("pov", this::testPov);
		test("skinFromFile", this::testSkinFromFile);
		test("settingsFile", this::testSettingsFile);
		test("gui", this::testGui);
		test("guiPages", this::testGuiPages);
		test("keybinds", this::testKeybinds);
	}

	private void testRecordingAndPlayback()
	{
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
			//? if >=1.21.8 {
			player(server).level().setBlock(pos, door, 2);
			player(server).level().setBlock(pos.above(), door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), 2);
			//?} elif <1.21.8 {
			/*player(server).serverLevel().setBlock(pos, door, 2);
			player(server).serverLevel().setBlock(pos.above(), door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), 2);
			*///?}
		});

		command("mocap recording start");
		ctx.waitTicks(20);
		run((server) -> player(server).gameMode.destroyBlock(pos));
		ctx.waitTicks(10);
		command("mocap recording stop");
		command("mocap recording save door");
		//? if >=1.21.8 {
		check(server((server) -> player(server).level().getBlockState(pos.above()).isAir()), "door should be broken while recording");
		//?} elif <1.21.8 {
		/*check(server((server) -> player(server).serverLevel().getBlockState(pos.above()).isAir()), "door should be broken while recording");
		*///?}

		command("mocap playback start door");
		ctx.waitTicks(5);
		//? if >=1.21.8 {
		check(server((server) -> player(server).level().getBlockState(pos).is(Blocks.OAK_DOOR)), "lower half should be restored");
		check(server((server) -> player(server).level().getBlockState(pos.above()).is(Blocks.OAK_DOOR)), "upper half should be restored");
		//?} elif <1.21.8 {
		/*check(server((server) -> player(server).serverLevel().getBlockState(pos).is(Blocks.OAK_DOOR)), "lower half should be restored");
		check(server((server) -> player(server).serverLevel().getBlockState(pos.above()).is(Blocks.OAK_DOOR)), "upper half should be restored");
		*///?}
		ctx.waitTicks(40);
		//? if >=1.21.8 {
		check(server((server) -> player(server).level().getBlockState(pos.above()).isAir()), "door should be broken again");
		//?} elif <1.21.8 {
		/*check(server((server) -> player(server).serverLevel().getBlockState(pos.above()).isAir()), "door should be broken again");
		*///?}
	}

	private void testPlacingBed()
	{
		//? if >=1.21.11 {
		Item bed = BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace("red_bed"));
		//?} elif <1.21.1 {
		/*Item bed = BuiltInRegistries.ITEM.get(new ResourceLocation("red_bed"));
		*///?} elif =1.21.1 {
		/*Item bed = BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace("red_bed"));
		*///?} elif >=1.21.3 && <1.21.11 {
		/*Item bed = BuiltInRegistries.ITEM.getValue(ResourceLocation.withDefaultNamespace("red_bed"));
		*///?}
		BlockPos pos = server((server) -> player(server).blockPosition().offset(-3, 0, 0));
		command("mocap recording start");
		ctx.waitTicks(5);
		run((server) ->
		{
			ItemStack itemStack = new ItemStack(bed);
			player(server).setItemInHand(InteractionHand.MAIN_HAND, itemStack);
			//? if >=1.21.8 {
			player(server).gameMode.useItemOn(player(server), player(server).level(), itemStack, InteractionHand.MAIN_HAND,
			//?} elif <1.21.8 {
			/*player(server).gameMode.useItemOn(player(server), player(server).serverLevel(), itemStack, InteractionHand.MAIN_HAND,
			*///?}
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
				//? if >=1.21.8 {
				.filter((p) -> player(server).level().getBlockState(p).getBlock() instanceof BedBlock).count());
				//?} elif <1.21.8 {
				/*.filter((p) -> player(server).serverLevel().getBlockState(p).getBlock() instanceof BedBlock).count());
				*///?}
	}

	private void testTrimAndSpeed()
	{
		long length = length("walk");
		command("mocap recordings trim walk 5t 15t walk_trimmed");
		check(length("walk_trimmed") == 10, "trimmed recording should have 10 ticks, got " + length("walk_trimmed") + " of " + length);

		Vec3 expected = positionAtTick("walk", 8), actual = positionAtTick("walk_trimmed", 3);
		check(expected.distanceTo(actual) < 0.01, "trimmed recording should follow the same path: " + expected + " / " + actual);

		command("mocap recordings trim door 1s end door_trimmed");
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

		command("mocap settings playback knockback false");
		command("mocap settings playback invulnerable_playback false");
		Vec3 start = hitActor();
		check(fakePlayers().get(0).position().distanceTo(start) < 0.01, "actor shouldn't have knockback when it's disabled");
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
		//? if >=1.21.8 {
		run((server) -> actor(server).hurtServer(player(server).level(), player(server).damageSources().playerAttack(player(server)), 100.0f));
		//?} elif <1.21.4 {
		/*run((server) -> actor(server).hurt(player(server).damageSources().playerAttack(player(server)), 100.0f));
		*///?} elif >=1.21.4 && <1.21.8 {
		/*run((server) -> actor(server).hurtServer(player(server).serverLevel(), player(server).damageSources().playerAttack(player(server)), 100.0f));
		*///?}
		ctx.waitTicks(3);
		//? if >=1.21.8 {
		int dropped = server((server) -> player(server).level().getEntitiesOfClass(ItemEntity.class, player(server).getBoundingBox().inflate(10.0))
		//?} elif <1.21.8 {
		/*int dropped = server((server) -> player(server).serverLevel().getEntitiesOfClass(ItemEntity.class, player(server).getBoundingBox().inflate(10.0))
		*///?}
				.stream().filter((e) -> e.getItem().is(Items.DIAMOND)).mapToInt((e) -> e.getItem().getCount()).sum()
				+ player(server).getInventory().countItem(Items.DIAMOND));
		check(dropped == 5, "actor should drop 5 diamonds, got " + dropped);
		ctx.waitTicks(30);
		check(fakePlayers().isEmpty(), "killed actor should disappear");

		command("mocap settings playback drop_items_on_death false");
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
			//? if >=1.21.8 {
			actor.hurtServer(player(server).level(), player(server).damageSources().playerAttack(player(server)), 1.0f);
			//?} elif <1.21.4 {
			/*actor.hurt(player(server).damageSources().playerAttack(player(server)), 1.0f);
			*///?} elif >=1.21.4 && <1.21.8 {
			/*actor.hurtServer(player(server).serverLevel(), player(server).damageSources().playerAttack(player(server)), 1.0f);
			*///?}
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
		//? if >=1.21.8 {
		run((server) -> player(server).teleportTo(player(server).level(), pos.x, pos.y, pos.z - 3.0, Set.of(), 0.0f, 0.0f, false));
		//?} elif <1.21.3 {
		/*run((server) -> player(server).teleportTo(player(server).serverLevel(), pos.x, pos.y, pos.z - 3.0, Set.of(), 0.0f, 0.0f));
		*///?} elif >=1.21.3 && <1.21.8 {
		/*run((server) -> player(server).teleportTo(player(server).serverLevel(), pos.x, pos.y, pos.z - 3.0, Set.of(), 0.0f, 0.0f, false));
		*///?}
		command("mocap playback modifiers set player_skin from_file test.png");
		command(String.format(Locale.ROOT, "mocap playback start_at stand %f %f %f", pos.x, pos.y, pos.z));
		ctx.waitTicks(20);
		//? if >=26.2 {
		ctx.runOnClient((minecraft) -> minecraft.gui.hud.getChat().clearMessages(false));
		check(!server((server) -> actor(server).getGameProfile().properties().get("mocap:skin_from_file").isEmpty()), "actor should have the skin property");
		//?} elif <1.20.2 {
		/*ctx.runOnClient((minecraft) -> minecraft.gui.getChat().clearMessages(false));
		ctx.takeScreenshot("skin_from_file");
		check(!server((server) -> actor(server).getGameProfile().getProperties().get("mocap:skin_from_file").isEmpty()), "actor should have the skin property");
		*///?} elif >=1.20.2 && <1.21.10 {
		/*ctx.runOnClient((minecraft) -> minecraft.gui.getChat().clearMessages(false));
		check(!server((server) -> actor(server).getGameProfile().getProperties().get("mocap:skin_from_file").isEmpty()), "actor should have the skin property");
		*///?} elif >=1.21.10 && <26.2 {
		/*ctx.runOnClient((minecraft) -> minecraft.gui.getChat().clearMessages(false));
		check(!server((server) -> actor(server).getGameProfile().properties().get("mocap:skin_from_file").isEmpty()), "actor should have the skin property");
		*///?}
		String texture = ctx.computeOnClient((minecraft) -> minecraft.level.players().stream().filter((p) -> p != minecraft.player)
				//? if >=1.21.10 {
				.map((p) -> ((net.minecraft.client.player.AbstractClientPlayer)p).getSkin().body().texturePath().toString()).findFirst().orElse(""));
				//?} elif <1.20.2 {
				/*.map((p) -> ((net.minecraft.client.player.AbstractClientPlayer)p).getSkinTextureLocation().toString()).findFirst().orElse(""));
				*///?} elif >=1.20.2 && <1.21.10 {
				/*.map((p) -> ((net.minecraft.client.player.AbstractClientPlayer)p).getSkin().texture().toString()).findFirst().orElse(""));
				*///?}
		check(texture.startsWith("mocap:"), "players should see the skin from the file, got " + texture);
		//? if >=1.20.2 {
		ctx.takeScreenshot("skin_from_file");
		//?}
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

	/** Keys can be changed in the controls menu, which does the same things. */
	private void testKeybinds()
	{
		List<String> names = ctx.computeOnClient((minecraft) -> Arrays.stream(minecraft.options.keyMappings)
				.map(KeyMapping::getName).filter((name) -> name.startsWith("key.mocap.")).toList());
		check(names.size() == 3, "all keys should be visible in controls: " + names);

		setGuiKey("key.keyboard.j");
		ctx.getInput().pressKey(InputConstants.KEY_K);
		ctx.waitTicks(5);
		//? if >=26.2 {
		check(ctx.computeOnClient((minecraft) -> minecraft.gui.screen() == null), "old key shouldn't open the menu");
		//?} elif <26.2 {
		/*check(ctx.computeOnClient((minecraft) -> minecraft.screen == null), "old key shouldn't open the menu");
		*///?}
		ctx.getInput().pressKey(InputConstants.KEY_J);
		ctx.waitForScreen(MocapScreen.class);
		ctx.setScreen(() -> null);
		setGuiKey("key.keyboard.k");
	}

	private void setGuiKey(String key)
	{
		ctx.runOnClient((minecraft) ->
		{
			for (KeyMapping keyMapping : minecraft.options.keyMappings)
			{
				if (keyMapping.getName().equals("key.mocap.open_gui")) { keyMapping.setKey(InputConstants.getKey(key)); }
			}
			KeyMapping.resetMapping();
		});
	}

	private void testGui()
	{
		ctx.getInput().pressKey(InputConstants.KEY_K);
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
		dragAt(0.2, 0.3, 150);
		ctx.waitTicks(10);
		double delay = sceneDelay();
		check(delay > 1.6 && delay < 20.0, "dragging element on the timeline should change its delay, got " + delay);
		ctx.takeScreenshot("gui_scenes_dragged");
		ctx.clickScreenButton("mocap.gui.element.apply");
		ctx.waitTicks(10);
		check(sceneDelay() == delay, "apply button shouldn't undo the change, got " + sceneDelay());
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
		//? if >=26.3 {
		ctx.getInput().pressMouse(1);
		//?} elif <26.3 {
		/*ctx.getInput().pressMouse(0);
		*///?}
	}

	private double sceneDelay()
	{
		return server((server) ->
		{
			SceneData data = new SceneData();
			data.load(CommandOutput.LOGS, SceneFile.get(CommandOutput.LOGS, "crowd"));
			return data.elements.get(1).getModifiers().getTimeModifiers().getWaitOnStart().seconds;
		});
	}

	private void dragAt(double x1, double x2, double y)
	{
		int[] size = ctx.computeOnClient((minecraft) -> new int[] {minecraft.getWindow().getWidth(), (int)minecraft.getWindow().getGuiScale()});
		ctx.getInput().setCursorPos(x1 * size[0], y * size[1]);
		//? if >=26.3 {
		ctx.getInput().holdMouse(1);
		//?} elif <26.3 {
		/*ctx.getInput().holdMouse(0);
		*///?}
		ctx.waitTick();
		ctx.getInput().setCursorPos(x2 * size[0], y * size[1]);
		ctx.waitTick();
		//? if >=26.3 {
		ctx.getInput().releaseMouse(1);
		//?} elif <26.3 {
		/*ctx.getInput().releaseMouse(0);
		*///?}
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

	/** Every command should be available in the GUI. */
	private void testGuiPages()
	{
		command("mocap recording start");
		ctx.waitTicks(20);
		command("mocap recording stop");
		command("mocap recording save gui_walk");
		command("mocap scenes add_to gui_scene gui_walk");
		command("mocap scenes add_to gui_scene gui_walk");

		// modifiers of a single recording
		ctx.setScreen(() -> new MocapScreen(MocapScreen.Tab.SCENES));
		ctx.waitTicks(10);
		selectRow(0, "gui_scene");
		ctx.waitTicks(3);
		selectTimelineElement("001-gui_walk");
		ctx.waitTicks(3);
		ctx.takeScreenshot("gui_scenes");
		ctx.clickScreenButton("mocap.gui.element.more");
		ctx.waitTicks(10);
		ctx.takeScreenshot("gui_modifiers");
		pressModifier("loop");
		setModifier("offset", "1 2.5 3");
		setModifier("skin_from_player", "Notch");
		var modifiers = elementModifiers(0);
		check(modifiers.getTimeModifiers().getLoop(), "first recording should be repeated");
		check(modifiers.getTransformations().getOffset().distanceTo(new Vec3(1.0, 2.5, 3.0)) < 0.001, "it should be moved, got " + modifiers.getTransformations().getOffset());
		check("Notch".equals(modifiers.getPlayerSkin().getPath()), "it should have a skin, got " + modifiers.getPlayerSkin().getPath());
		check(elementModifiers(1).areDefault(), "the other one shouldn't be changed");
		ctx.takeScreenshot("gui_modifiers_changed");

		// whole scene
		ctx.clickScreenButton("mocap.gui.tab.scenes");
		ctx.waitTicks(8);
		ctx.clickScreenButton("mocap.gui.scenes.all");
		ctx.waitTicks(10);
		ctx.takeScreenshot("gui_whole_scene");
		setModifier("speed", "2");
		check(elementModifiers(0).getTimeModifiers().getSpeed() == 2.0 && elementModifiers(1).getTimeModifiers().getSpeed() == 2.0, "both should be faster");
		check(elementModifiers(0).getTimeModifiers().getLoop() && !elementModifiers(1).getTimeModifiers().getLoop(), "other modifiers should stay different");

		// everything played by this player
		ctx.clickScreenButton("mocap.gui.tab.playing");
		ctx.waitTicks(8);
		ctx.takeScreenshot("gui_playing");
		ctx.clickScreenButton("mocap.gui.playing.modifiers");
		ctx.waitTicks(10);
		setModifier("player_name", "Alex");
		command("mocap play gui_walk");
		ctx.waitTicks(3);
		//? if >=1.21.10 {
		check(server((server) -> actor(server).getGameProfile().name()).equals("Alex"), "own modifiers should be used");
		//?} elif <1.21.10 {
		/*check(server((server) -> actor(server).getGameProfile().getName()).equals("Alex"), "own modifiers should be used");
		*///?}
		command("mocap playback stop_all");
		ctx.takeScreenshot("gui_own_modifiers");
		ctx.clickScreenButton("mocap.gui.modifiers.reset");
		ctx.waitTicks(8);

		// army and other commands
		ctx.clickScreenButton("mocap.gui.tab.recordings");
		ctx.waitTicks(8);
		selectRow(0, "gui_walk");
		ctx.waitTicks(3);
		ctx.takeScreenshot("gui_recordings");
		ctx.clickScreenButton("mocap.gui.army");
		ctx.waitTicks(8);
		setField("mocap.gui.field.army.scene", "gui_army");
		setField("mocap.gui.field.army.count", "6");
		setField("mocap.gui.field.army.max_delay", "2");
		setField("mocap.gui.field.army.names", "Guard");
		ctx.takeScreenshot("gui_army");
		ctx.clickScreenButton("mocap.gui.army.create");
		ctx.waitTicks(8);
		check(sceneElements(".gui_army").size() == 6, "army should have 6 soldiers, got " + sceneElements(".gui_army").size());
		ctx.clickScreenButton("mocap.gui.other");
		ctx.waitTicks(8);
		ctx.clickScreenButton("mocap.gui.other.recording_info");
		ctx.waitTicks(10);
		ctx.takeScreenshot("gui_other");
		//? if >=1.21.10 {
		String player = server((server) -> server.getPlayerList().getPlayers().get(0).getGameProfile().name());
		//?} elif <1.21.10 {
		/*String player = server((server) -> server.getPlayerList().getPlayers().get(0).getGameProfile().getName());
		*///?}
		setField("mocap.gui.field.other.player", player);
		setField("mocap.gui.field.other.duration", "1s");
		setField("mocap.gui.field.other.save_as", "gui_timed");
		ctx.clickScreenButton("mocap.gui.other.record_player");
		ctx.waitTicks(5);
		command("tp @s ~ ~ ~1"); // recording starts with the first action
		ctx.waitTicks(35);
		check(server((server) -> java.nio.file.Files.exists(net.mt1006.mocap.mocap.files.Files.recordingsDirectory.toPath().resolve("gui_timed.mcmocap_rec"))), "recording with a time should be saved");
		setField("mocap.gui.field.other.tick", "5");
		ctx.clickScreenButton("mocap.gui.play");
		ctx.waitTicks(3);
		check(!fakePlayers().isEmpty(), "play button should start from a tick");
		command("mocap playback stop_all");
		ctx.setScreen(() -> null);
		command("mocap playback modifiers reset");
	}

	private List<net.mt1006.mocap.api.v1.controller.playable.MocapSceneElement> sceneElements(String scene)
	{
		return server((server) ->
		{
			net.mt1006.mocap.mocap.files.SceneData data = new net.mt1006.mocap.mocap.files.SceneData();
			data.load(net.mt1006.mocap.api.v1.io.CommandOutput.DUMMY, net.mt1006.mocap.mocap.playing.playable.SceneFile.get(net.mt1006.mocap.api.v1.io.CommandOutput.DUMMY, scene));
			return List.copyOf(data.elements);
		});
	}

	private net.mt1006.mocap.api.v1.modifiers.MocapModifiers elementModifiers(int pos)
	{
		return sceneElements(".gui_scene").get(pos).getModifiers();
	}

	/** Package-private methods of the GUI are called with reflection, so it stays the same for players. */
	private static Object call(Object object, String method, Object... args)
	{
		for (Class<?> type = object.getClass(); type != null; type = type.getSuperclass())
		{
			for (var m : type.getDeclaredMethods())
			{
				if (!m.getName().equals(method) || m.getParameterCount() != args.length) { continue; }
				m.setAccessible(true);
				try { return m.invoke(object, args); }
				catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
			}
		}
		throw new AssertionError("no method " + method);
	}

	private void selectRow(int list, String name)
	{
		//? if >=26.2 {
		ctx.runOnClient((minecraft) -> call(minecraft.gui.screen(), "selectForTest", name));
		//?} elif <26.2 {
		/*ctx.runOnClient((minecraft) -> call(minecraft.screen, "selectForTest", name));
		*///?}
	}

	private void selectTimelineElement(String id)
	{
		//? if >=26.2 {
		ctx.runOnClient((minecraft) -> call(minecraft.gui.screen(), "selectElementForTest", id));
		//?} elif <26.2 {
		/*ctx.runOnClient((minecraft) -> call(minecraft.screen, "selectElementForTest", id));
		*///?}
	}

	private void pressModifier(String name)
	{
		setModifier(name, null);
	}

	/** Uses the button of the row, for text it's entered in its field at first. */
	private void setModifier(String name, String value)
	{
		//? if >=26.2 {
		ctx.runOnClient((minecraft) -> call(minecraft.gui.screen(), "useRowForTest", name, value == null ? "" : value));
		//?} elif <26.2 {
		/*ctx.runOnClient((minecraft) -> call(minecraft.screen, "useRowForTest", name, value == null ? "" : value));
		*///?}
		ctx.waitTicks(10);
	}

	private void setField(String key, String value)
	{
		//? if >=26.2 {
		ctx.runOnClient((minecraft) -> minecraft.gui.screen().children().forEach((child) ->
		//?} elif <26.2 {
		/*ctx.runOnClient((minecraft) -> minecraft.screen.children().forEach((child) ->
		*///?}
		{
			if (child instanceof net.minecraft.client.gui.components.EditBox box && box.getMessage().equals(net.minecraft.network.chat.Component.translatable(key))) { box.setValue(value); }
		}));
	}
}
