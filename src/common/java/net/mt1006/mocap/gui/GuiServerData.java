package net.mt1006.mocap.gui;

import net.mt1006.mocap.api.v1.modifiers.MocapModifiers;
import net.mt1006.mocap.command.CommandsContext;
import net.mt1006.mocap.command.commands.MocapCommand;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import net.minecraft.server.level.ServerPlayer;
//? if >=1.21.11 {
import net.minecraft.server.permissions.PermissionLevel;
//?}
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.api.v1.controller.playable.MocapSceneElement;
import net.mt1006.mocap.api.v1.io.CommandOutput;
import net.mt1006.mocap.mocap.files.RecordingData;
import net.mt1006.mocap.mocap.files.RecordingFiles;
import net.mt1006.mocap.mocap.files.SceneData;
import net.mt1006.mocap.mocap.files.SceneFiles;
import net.mt1006.mocap.mocap.playing.PlaybackManager;
import net.mt1006.mocap.mocap.playing.PovManager;
import net.mt1006.mocap.mocap.playing.playable.RecordingFile;
import net.mt1006.mocap.mocap.playing.playable.SceneFile;
import net.mt1006.mocap.mocap.playing.playback.PlaybackRoot;
import net.mt1006.mocap.mocap.recording.RecordingContext;
import net.mt1006.mocap.mocap.recording.RecordingManager;
import net.mt1006.mocap.mocap.settings.AddonSettings;
import net.mt1006.mocap.mocap.settings.SettingFields;
import net.mt1006.mocap.mocap.settings.SettingGroups;
import net.mt1006.mocap.mocap.settings.Settings;

import java.io.File;
import java.util.*;

/**
 * Prepares data displayed by the GUI. Files are located on the server, so client has to ask for them.
 * It's read-only - GUI does everything by executing normal commands, so their permissions apply.
 */
public class GuiServerData
{
	private static final int MAX_LISTED_FILES = 2000;
	private static final long LENGTH_LOADING_BUDGET_NS = 15_000_000;
	private static final Map<String, CachedLength> lengthCache = new HashMap<>();
	private record CachedLength(long modified, long size, long ticks) {}

	public static String create(ServerPlayer player, boolean withFiles)
	{
		JsonObject json = new JsonObject();
		boolean allowed = MocapCommand.isAllowed(player.createCommandSourceStack());
		json.addProperty("allowed", allowed);
		if (!allowed) { return json.toString(); }

		addState(json, player);
		if (withFiles)
		{
			json.add("recordings", getRecordings());
			json.add("scenes", getScenes());
			json.add("settings", getSettings());
			json.add("modifiers", getModifiers(CommandsContext.get(player).modifiers));
		}
		return json.toString();
	}

	private static void addState(JsonObject json, ServerPlayer player)
	{
		Collection<RecordingContext> contexts = RecordingManager.bySourcePlayer(player);
		json.addProperty("recording_count", contexts.size());
		if (!contexts.isEmpty())
		{
			RecordingContext ctx = contexts.iterator().next();
			json.addProperty("recording_state", ctx.getState().name());
			json.addProperty("recording_ticks", ctx.getTick());
		}

		JsonArray playbacks = new JsonArray();
		for (PlaybackRoot playback : PlaybackManager.playbacks)
		{
			if (playback.isHidden() || playback.isFinished()) { continue; }

			JsonObject object = new JsonObject();
			object.addProperty("id", playback.getId());
			object.addProperty("name", playback.getRootName());
			object.addProperty("tick", playback.getCurrentTick());
			object.addProperty("paused", playback.isPaused());
			object.addProperty("actors", playback.getActors().size());
			playbacks.add(object);
		}
		json.add("playbacks", playbacks);
		json.addProperty("watching", PovManager.isWatching(player));
	}

	private static JsonArray getRecordings()
	{
		JsonArray array = new JsonArray();
		List<String> names = RecordingFiles.list();
		if (names == null) { return array; }

		long deadline = System.nanoTime() + LENGTH_LOADING_BUDGET_NS;
		for (String name : names.subList(0, Math.min(names.size(), MAX_LISTED_FILES)))
		{
			JsonObject object = new JsonObject();
			object.addProperty("name", name);
			object.addProperty("ticks", getLength(name, deadline));
			array.add(object);
		}
		return array;
	}

	/** Returns -1 if it wasn't loaded yet - whole file has to be parsed, so only a few of them are loaded at once. */
	private static long getLength(String name, long deadline)
	{
		RecordingFile recordingFile = RecordingFile.get(CommandOutput.DUMMY, name);
		if (recordingFile == null) { return -1; }

		File file = recordingFile.getFile();
		CachedLength cached = lengthCache.get(name);
		if (cached != null && cached.modified == file.lastModified() && cached.size == file.length()) { return cached.ticks; }
		if (System.nanoTime() > deadline) { return -1; }

		long ticks = 0;
		try
		{
			RecordingData data = new RecordingData();
			if (data.load(CommandOutput.DUMMY, recordingFile)) { ticks = data.tickCount; }
		}
		catch (Exception e) { MocapMod.LOGGER.warn("Failed to read length of recording \"{}\"", name); }

		lengthCache.put(name, new CachedLength(file.lastModified(), file.length(), ticks));
		return ticks;
	}

	private static JsonArray getScenes()
	{
		JsonArray array = new JsonArray();
		List<String> names = SceneFiles.list();
		if (names == null) { return array; }

		for (String name : names.subList(0, Math.min(names.size(), MAX_LISTED_FILES)))
		{
			JsonObject object = new JsonObject();
			object.addProperty("name", name);

			JsonArray elements = new JsonArray();
			SceneData data = new SceneData();
			if (data.load(CommandOutput.DUMMY, SceneFile.get(CommandOutput.DUMMY, name)))
			{
				for (MocapSceneElement element : data.elements)
				{
					JsonObject elementObject = new JsonObject();
					elementObject.addProperty("name", element.getName());
					elementObject.addProperty("delay", element.getModifiers().getTimeModifiers().getWaitOnStart().seconds);
					elementObject.addProperty("speed", element.getModifiers().getTimeModifiers().getSpeed());

					String playerName = element.getModifiers().getPlayerName();
					if (playerName != null) { elementObject.addProperty("player", playerName); }
					elementObject.add("modifiers", getModifiers(element.getModifiers()));
					elements.add(elementObject);
				}
			}
			object.add("elements", elements);
			array.add(object);
		}
		return array;
	}

	/** The same format as in scene files, so values that aren't changed are skipped. */
	private static JsonObject getModifiers(MocapModifiers modifiers)
	{
		JsonObject object = new JsonObject();
		modifiers.save(new SceneFiles.Writer(object));
		return object;
	}

	private static JsonArray getSettings()
	{
		JsonArray array = new JsonArray();
		for (String groupName : List.of("recording", "playback", "advanced"))
		{
			SettingGroups.Group group = Settings.getGroup(groupName);
			if (group == null) { continue; }

			for (SettingFields.Field<?> field : group.fields) { array.add(getSetting(groupName, field)); }
		}

		for (AddonSettings group : Settings.getAddonGroups())
		{
			for (AddonSettings.Setting<?> setting : group.getSettings())
			{
				// name of the group is also used in the command
				JsonObject object = getSetting(AddonSettings.CATEGORY + " " + group.id, setting.field);
				object.addProperty("addon", group.title);
				object.addProperty("description", setting.description);
				array.add(object);
			}
		}
		return array;
	}

	private static JsonObject getSetting(String groupName, SettingFields.Field<?> field)
	{
		JsonObject object = new JsonObject();
		object.addProperty("group", groupName);
		object.addProperty("name", field.name);
		object.addProperty("value", field.valToString());
		object.addProperty("default", field.isDefault());

		List<String> options = field.getOptions();
		if (options != null)
		{
			JsonArray optionArray = new JsonArray();
			options.forEach((option) -> optionArray.add(new JsonPrimitive(option)));
			object.add("options", optionArray);
		}
		object.addProperty("quoted", field instanceof SettingFields.StringField);
		return object;
	}
}
