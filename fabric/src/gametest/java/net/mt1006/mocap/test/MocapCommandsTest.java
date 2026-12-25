package net.mt1006.mocap.test;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.api.v1.io.CommandOutput;
import net.mt1006.mocap.mocap.files.Files;
import net.mt1006.mocap.mocap.files.RecordingData;
import net.mt1006.mocap.mocap.files.RecordingFiles;
import net.mt1006.mocap.mocap.files.SceneFiles;
import net.mt1006.mocap.mocap.playing.PlaybackManager;
import net.mt1006.mocap.mocap.playing.playable.RecordingFile;
import net.mt1006.mocap.mocap.recording.RecordingManager;

import java.io.File;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Tests for commands and recording files. */
public class MocapCommandsTest extends MocapTestBase
{
	private static final List<String> CHAT = new CopyOnWriteArrayList<>();

	@Override protected void runTests()
	{
		ClientReceiveMessageEvents.GAME.register((message, overlay) -> CHAT.add(message.getString()));
		test("shortCommands", this::testShortCommands);
		test("optionalArguments", this::testOptionalArguments);
		test("sceneCommands", this::testSceneCommands);
		test("fileFormat", this::testFileFormat);
		test("itemCounts", this::testItemCounts);
		test("deathMessage", this::testDeathMessage);
		test("oldRecordings", this::testOldRecordings);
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
		ctx.waitTicks(20);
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
		check(heldItems().equals("5 minecraft:dirt 64 minecraft:torch"), "wrong items: " + heldItems());
		ctx.waitTicks(20);
		check(heldItems().equals("5 minecraft:stone 64 minecraft:torch"), "wrong items after changing one of them: " + heldItems());
	}

	private String heldItems()
	{
		return server((server) -> actor(server).getItemBySlot(EquipmentSlot.MAINHAND) + " " + actor(server).getItemBySlot(EquipmentSlot.OFFHAND));
	}

	private void testDeathMessage()
	{
		command("gamerule doImmediateRespawn true");
		command("mocap recording start");
		ctx.waitTicks(10);
		run((server) -> player(server).kill(player(server).serverLevel()));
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
