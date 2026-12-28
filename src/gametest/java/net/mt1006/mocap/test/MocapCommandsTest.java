package net.mt1006.mocap.test;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
//? if >=1.21.4 {
import net.minecraft.client.gui.components.AbstractScrollArea;
//?}
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
//? if >=1.21.10 {
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
//?}
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.api.v1.MocapAPI;
import net.mt1006.mocap.api.v1.extension.MocapExtension;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.MocapSetting;
import net.mt1006.mocap.api.v1.extension.MocapSettings;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import net.mt1006.mocap.api.v1.io.CommandOutput;
import net.mt1006.mocap.gui.GuiClientData;
import net.mt1006.mocap.gui.MocapScreen;
import net.mt1006.mocap.mocap.files.Files;
import net.mt1006.mocap.mocap.files.RecordingData;
import net.mt1006.mocap.mocap.files.RecordingFiles;
import net.mt1006.mocap.mocap.files.SceneFiles;
import net.mt1006.mocap.mocap.playing.PlaybackManager;
import net.mt1006.mocap.mocap.playing.playable.RecordingFile;
import net.mt1006.mocap.mocap.recording.RecordingManager;
import net.mt1006.mocap.mocap.settings.Settings;

import java.io.File;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Tests for commands and recording files. */
public class MocapCommandsTest extends MocapTestBase
{
	private static final List<String> CHAT = new CopyOnWriteArrayList<>();
	private MocapSettings testSettings = null;
	private static final List<String> USED_VALUES = new CopyOnWriteArrayList<>();
	private static MocapSetting<Boolean> switchSetting;
	private static MocapSetting<Double> numberSetting;
	private MocapSetting<GameType> enumSetting;

	@Override protected void runTests()
	{
		ClientReceiveMessageEvents.GAME.register((message, overlay) -> CHAT.add(message.getString()));
		if (testSettings == null) { registerTestAddon(); } // it has to be done before loading a world
		test("addonSettings", this::testAddonSettings);
		test("settingsPerRecording", this::testSettingsPerRecording);
		test("sceneLoops", this::testSceneLoops);
		test("shortCommands", this::testShortCommands);
		test("optionalArguments", this::testOptionalArguments);
		test("sceneCommands", this::testSceneCommands);
		test("fileFormat", this::testFileFormat);
		test("itemCounts", this::testItemCounts);
		test("deathMessage", this::testDeathMessage);
		test("oldRecordings", this::testOldRecordings);
	}

	private void registerTestAddon()
	{
		MocapExtension extension = MocapAPI.registerExtension("test_addon", (short)1);
		extension.registerStateAction(0, (reader, data) -> new TestState(), (entity) -> new TestState());
		testSettings = extension.createSettings("test", "Test Addon");
		switchSetting = testSettings.addBoolean("replay_ships", true, "Moves ships too");
		testSettings.addInteger("max_ships", 5, "How many ships can be moved");
		numberSetting = testSettings.addDouble("ship_speed", 1.5, "Speed of ships");
		testSettings.addString("ship_name", "", "Name of new ships");
		enumSetting = testSettings.addEnum("game_mode", GameType.SURVIVAL, "Just something with a few options");
	}

	/** Only remembers which value of the setting it got. */
	private static class TestState implements MocapStateAction
	{
		@Override public boolean differs(MocapStateAction previousAction) { return false; }
		@Override public boolean shouldBeInitialized() { return true; }
		@Override public void write(Writer writer, MocapRecordingData data) {}

		@Override public Result execute(MocapActionContext ctx)
		{
			USED_VALUES.add(switchSetting.get(ctx) + " " + numberSetting.get(ctx));
			return Result.OK;
		}
	}

	private List<String> playAndGetValues(String command)
	{
		USED_VALUES.clear();
		command(command);
		ctx.waitTicks(5);
		command("mocap playback stop_all");
		ctx.waitTicks(2);
		return USED_VALUES.stream().distinct().sorted().toList();
	}

	/** "make the settings [...] recording-specific so u can have multiple types" */
	private void testSettingsPerRecording()
	{
		command("mocap settings addons test replay_ships true");
		command("mocap settings addons test ship_speed 1.5");
		record("with_state", 20);
		command("mocap scenes add_to both with_state");
		command("mocap scenes add_to both with_state");
		command("mocap scenes modify both 2 addon_setting test replay_ships false");
		command("mocap scenes modify both 2 addon_setting test ship_speed 4");
		List<String> values = playAndGetValues("mocap play .both");
		check(values.equals(List.of("false 4.0", "true 1.5")), "every recording should use its own value, got " + values);

		command("mocap settings addons test replay_ships false");
		values = playAndGetValues("mocap play .both");
		check(values.equals(List.of("false 1.5", "false 4.0")), "the other one should use the setting of the world, got " + values);

		CHAT.clear();
		command("mocap scenes info both 2");
		ctx.waitTicks(3);
		check(chatMessages().contains("test.replay_ships") && chatMessages().contains("false"), "it should be listed: " + chatMessages());
		command("mocap scenes modify both 2 addon_setting test ship_speed inherited");
		values = playAndGetValues("mocap play .both");
		check(values.equals(List.of("false 1.5")), "it should be possible to remove it, got " + values);

		// only for the next playbacks of this player
		command("mocap playback modifiers set addon_setting test replay_ships true");
		values = playAndGetValues("mocap play with_state");
		check(values.equals(List.of("true 1.5")), "modifiers of the player should be used, got " + values);
		command("mocap playback modifiers reset");
	}

	private void testAddonSettings()
	{
		check(switchSetting.get() && numberSetting.get() == 1.5, "settings should have default values");
		command("mocap settings addons test replay_ships false");
		command("mocap settings addons test ship_speed 2.5");
		command("mocap settings addons test ship_name \"a=b\"");
		command("mocap settings addons test game_mode adventure");
		check(server((server) -> !switchSetting.get() && numberSetting.get() == 2.5 && enumSetting.get() == GameType.ADVENTURE), "commands should change settings");

		CHAT.clear();
		command("mocap settings addons test replay_ships");
		ctx.waitTicks(3);
		check(chatMessages().contains("Moves ships too"), "there should be a description: " + chatMessages());

		// like after restarting the game
		run((server) -> { Settings.unload(); check(switchSetting.get(), "default value should be back"); Settings.load(); });
		check(server((server) -> !switchSetting.get() && numberSetting.get() == 2.5 && enumSetting.get() == GameType.ADVENTURE), "settings should be saved");
		check(server((server) -> Settings.START_INSTANTLY.val), "other settings should be loaded too");

		ctx.setScreen(() -> new MocapScreen(MocapScreen.Tab.SETTINGS));
		ctx.waitTicks(10);
		List<GuiClientData.Setting> received = ctx.computeOnClient((minecraft) -> GuiClientData.settings.stream().filter((s) -> "Test Addon".equals(s.addon())).toList());
		check(received.size() == 5, "menu should have all 5 settings of the addon: " + received);
		check(received.get(0).name().equals("replay_ships") && received.get(0).value().equals("false") && !received.get(0).isDefault()
				&& "Moves ships too".equals(received.get(0).description()), "wrong setting in the menu: " + received.get(0));
		//? if >=26.2 {
		ctx.runOnClient((minecraft) -> minecraft.gui.screen().children().forEach((child) ->
		//?} elif <26.2 {
		/*ctx.runOnClient((minecraft) -> minecraft.screen.children().forEach((child) ->
		*///?}
		{
			//? if >=1.21.4 {
			if (child instanceof AbstractScrollArea list) { list.setScrollAmount(100000.0); }
			//?} elif <1.21.4 {
			/*if (child instanceof ContainerObjectSelectionList<?> list) { list.setScrollAmount(100000.0); }
			*///?}
		}));
		ctx.waitTicks(3);
		ctx.takeScreenshot("addon_settings");

		// the button of the first one, like a player would click it
		boolean clicked = ctx.computeOnClient((minecraft) ->
		{
			//? if >=26.2 {
			for (GuiEventListener list : minecraft.gui.screen().children())
			//?} elif <26.2 {
			/*for (GuiEventListener list : minecraft.screen.children())
			*///?}
			{
				if (!(list instanceof ContainerObjectSelectionList<?> rows)) { continue; }
				for (var row : rows.children())
				{
					if (row.children().size() == 1 && row.children().get(0) instanceof Button button && rows.children().indexOf(row) == rows.children().size() - 5)
					{
						//? if >=1.21.10 {
						button.onPress(new MouseButtonEvent(0.0, 0.0, new MouseButtonInfo(0, 0)));
						//?} elif <1.21.10 {
						/*button.onPress();
						*///?}
						return true;
					}
				}
			}
			return false;
		});
		ctx.waitTicks(5);
		check(clicked && server((server) -> switchSetting.get()), "button in the menu should change the setting");
		ctx.setScreen(() -> null);
	}

	/** If everything in a scene repeats, the scene does too. Otherwise loops end together with the other recordings. */
	private void testSceneLoops()
	{
		record("short_loop", 20);
		record("longer", 50);
		command("mocap scenes add_to only_loops short_loop");
		command("mocap scenes add_to only_loops short_loop");
		command("mocap scenes modify only_loops time loop true");
		command("mocap play .only_loops");
		ctx.waitTicks(90);
		check(playbacks() == 1 && fakePlayers().size() == 2, "scene should repeat, playbacks " + playbacks() + ", actors " + fakePlayers().size());
		command("mocap playback stop_all");
		ctx.waitTicks(2);
		check(playbacks() == 0 && fakePlayers().isEmpty(), "it should be possible to stop it");

		// the inner scene doesn't keep the outer one alive
		command("mocap scenes add_to mixed .only_loops");
		command("mocap scenes add_to mixed longer");
		command("mocap play .mixed");
		ctx.waitTicks(30);
		check(fakePlayers().size() == 3, "all actors should be playing, got " + fakePlayers().size());
		ctx.waitTicks(50);
		check(playbacks() == 0 && fakePlayers().isEmpty(), "scene should end with the longest recording, playbacks " + playbacks() + ", actors " + fakePlayers().size());

		command("mocap play .only_loops");
		ctx.waitTicks(5);
		command("mocap playback stop_all");
		ctx.waitTicks(2);
	}

	private void testShortCommands()
	{
		command("mocap record short");
		ctx.waitTicks(10);
		check(server((server) -> RecordingManager.isActive()), "\"/mocap record\" should start recording");
		command("mocap stop");
		check(server((server) -> !RecordingManager.isActive() && RecordingFiles.list().contains("short")), "\"/mocap stop\" should save the recording");

		command("mocap record short");
		check(server((server) -> !RecordingManager.isActive()), "it shouldn't start when recording with this name already exists");

		command("mocap play short");
		check(playbacks() == 1, "\"/mocap play\" should start playback");
		command("mocap stop");
		ctx.waitTicks(2);
		check(playbacks() == 0, "\"/mocap stop\" should stop playbacks when nothing is recorded");

		command("mocap playback replay");
		check(playbacks() == 1, "last playback should be started again");
		command("mocap playback stop_all");
		ctx.waitTicks(2);
		CHAT.clear();
		command("mocap play shrot");
		ctx.waitTicks(5);
		check(playbacks() == 0, "playing recording that doesn't exist shouldn't do anything");
		check(chatMessages().contains("Did you mean \"short\"?"), "there should be a hint after misspelling a name: " + chatMessages());
	}

	private void testOptionalArguments()
	{
		command("mocap recording start");
		ctx.waitTicks(40);
		command("mocap recording stop");
		int before = server((server) -> RecordingFiles.list().size());
		command("mocap recording save");
		check(server((server) -> RecordingFiles.list().size()) == before + 1, "recording should be saved with an automatic name");
		String name = server((server) -> RecordingFiles.list().stream().filter((s) -> s.startsWith("player")).findFirst().orElse(null));
		check(name != null, "recording should be named after the player");

		command("mocap play " + name);
		command("mocap playback pause");
		check(server((server) -> PlaybackManager.playbacks.iterator().next().isPaused()), "the only playback should be paused");
		command("mocap playback pause");
		command("mocap playback teleport_to");
		command("mocap play " + name);
		command("mocap playback stop");
		ctx.waitTicks(2);
		check(playbacks() == 2, "it shouldn't guess which one of multiple playbacks should be stopped");
		command("mocap playback stop_all");
		ctx.waitTicks(2);

		command("mocap recordings trim " + name + " 0 1s");
		check(server((server) -> RecordingFiles.list().contains(name + "_trimmed1")), "trimmed recording should have an automatic name");
		command("mocap recordings delete " + name + "_trimmed1");
		check(server((server) -> !RecordingFiles.list().contains(name + "_trimmed1")), "recording should be deleted");
	}

	private void testSceneCommands()
	{
		record("in_scene", 20);
		command("mocap scenes add_to new_scene in_scene");
		check(server((server) -> SceneFiles.list().contains(".new_scene")), "scene should be created automatically");
		command("mocap play new_scene");
		check(playbacks() == 1, "scene should be played even without a dot before its name");
		command("mocap playback stop_all");
		ctx.waitTicks(2);
		command("mocap scenes delete new_scene");
		check(server((server) -> !SceneFiles.list().contains(".new_scene")), "scene should be deleted");
	}

	/** Recordings have to be readable by the original version of this mod. */
	private void testFileFormat()
	{
		record("format", 20);
		File file = server((server) -> new File(Files.recordingsDirectory, "format.mcmocap_rec"));
		check(file.getPath().contains("mocap_files"), "recordings should be stored in the same directory as in the original mod: " + file);
		byte version = server((server) -> Files.loadFile(file)[0]);
		check(version == -5, "wrong format version: " + version);
	}

	private void testItemCounts()
	{
		run((server) ->
		{
			player(server).setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIRT, 5));
			player(server).setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TORCH, 64));
		});
		ctx.waitTicks(2);
		command("mocap recording start");
		//? if >=1.21.1 {
		ctx.waitTicks(60);
		//?} elif <1.21.1 {
		/*ctx.waitTicks(20);
		*///?}
		run((server) -> player(server).setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STONE, 5)));
		ctx.waitTicks(30);
		save("counts");
		run((server) ->
		{
			player(server).setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
			player(server).setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
		});

		command("mocap play counts");
		ctx.waitTicks(10);
		//? if >=1.21.1 {
		check(heldItems().equals("5 minecraft:dirt 64 minecraft:torch"), "wrong items: " + heldItems());
		for (int i = 0; i < 200 && heldItems().equals("5 minecraft:dirt 64 minecraft:torch"); i++) { ctx.waitTick(); }
		check(heldItems().equals("5 minecraft:stone 64 minecraft:torch"), "wrong items after changing one of them: " + heldItems());
		//?} elif <1.21.1 {
		/*check(heldItems().equals("5 dirt 64 torch"), "wrong items: " + heldItems());
		ctx.waitTicks(20);
		check(heldItems().equals("5 stone 64 torch"), "wrong items after changing one of them: " + heldItems());
		*///?}
	}

	private String heldItems()
	{
		return server((server) -> actor(server).getItemBySlot(EquipmentSlot.MAINHAND) + " " + actor(server).getItemBySlot(EquipmentSlot.OFFHAND));
	}

	private void testDeathMessage()
	{
		//? if >=1.21.11 {
		command("gamerule immediate_respawn true");
		//?} elif <1.21.11 {
		/*command("gamerule doImmediateRespawn true");
		*///?}
		command("mocap recording start");
		ctx.waitTicks(10);
		//? if >=1.21.8 {
		run((server) -> player(server).kill(player(server).level()));
		//?} elif <1.21.3 {
		/*run((server) -> player(server).kill());
		*///?} elif >=1.21.3 && <1.21.8 {
		/*run((server) -> player(server).kill(player(server).serverLevel()));
		*///?}
		ctx.waitTicks(30);
		save("death");

		CHAT.clear();
		command("mocap play death SomeActor");
		ctx.waitTicks(20);
		String messages = chatMessages();
		check(messages.contains("SomeActor") && !messages.contains("Player0 "), "death message should contain name of the actor: " + messages);
	}

	/** Files from the directory given in environment variables, made by the original mod and older versions of this one. */
	private void testOldRecordings()
	{
		String directory = System.getenv("MOCAP_OLD_RECORDINGS");
		if (directory == null) { return; }

		for (File file : new File(directory).listFiles())
		{
			String name = file.getName().substring(0, file.getName().indexOf('.'));
			run((server) ->
			{
				java.nio.file.Files.copy(file.toPath(), new File(Files.recordingsDirectory, file.getName()).toPath());
				net.mt1006.mocap.command.CommandSuggestions.refresh();
			});

			int actions = server((server) ->
			{
				RecordingData data = new RecordingData();
				check(data.load(CommandOutput.LOGS, RecordingFile.get(CommandOutput.LOGS, name)), "old recording should be loaded: " + name);
				return data.actions.size();
			});

			command("mocap settings playback dimension_source current");
			command("mocap play " + name);
			check(fakePlayers().size() == 1, "old recording should be played: " + name);
			ctx.waitTicks(30);
			check(playbacks() == 1, "old recording should be still playing: " + name);
			System.out.println("OLD RECORDING: " + name + " - " + actions + " actions, played correctly");
			command("mocap playback stop_all");
			ctx.waitTicks(2);
		}
	}

	private int playbacks()
	{
		return server((server) -> PlaybackManager.playbacks.size());
	}

	private String chatMessages()
	{
		return CHAT.toString();
	}

	private void record(String name, int ticks)
	{
		command("mocap recording start");
		ctx.waitTicks(ticks);
		save(name);
	}

	private void save(String name)
	{
		command("mocap recording stop");
		command("mocap recording save " + name);
	}
}
