package net.mt1006.mocap.gui;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.mt1006.mocap.network.MocapPacketC2S;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** The latest data for GUI received from the server. It's only accessed from the client thread. */
public class GuiClientData
{
	public record Playback(String id, String name, int tick, boolean paused, int actors) {}
	public record Recording(String name, long ticks) {}
	public record Scene(String name, List<SceneElement> elements) {}
	public record SceneElement(String name, double delay, double speed, String player, JsonObject modifiers) {}
	public record Setting(String group, String name, String value, boolean isDefault, @Nullable List<String> options, boolean quoted,
						  @Nullable String addon, @Nullable String description) {}

	public enum RecordingState { NONE, WAITING_FOR_ACTION, RECORDING, WAITING_FOR_DECISION }

	public static boolean received = false;
	public static boolean allowed = false;
	public static RecordingState recordingState = RecordingState.NONE;
	public static int recordingTicks = 0;
	public static boolean watching = false;
	public static List<Playback> playbacks = List.of();
	public static List<Recording> recordings = List.of();
	public static List<Scene> scenes = List.of();
	public static List<Setting> settings = List.of();
	/** Modifiers used for all playbacks started by this player. */
	public static JsonObject ownModifiers = new JsonObject();
	private static boolean openWhenStopped = false;

	public static void request(boolean withFiles)
	{
		MocapPacketC2S.sendRequestGuiData(withFiles);
	}

	/** Opens GUI if recording turns out to be stopped, so it can be saved. */
	public static void requestAfterToggle()
	{
		openWhenStopped = true;
		request(true);
	}

	/** Returns length of a recording or scene in seconds, or a negative value if it isn't known. */
	public static double getLength(String name, int depth)
	{
		if (!name.startsWith("."))
		{
			for (Recording recording : recordings)
			{
				if (recording.name().equals(name)) { return recording.ticks() / 20.0; }
			}
			return -1.0;
		}

		double length = -1.0;
		for (Scene scene : scenes)
		{
			if (!scene.name().equals(name) || depth > 8) { continue; }
			for (SceneElement element : scene.elements())
			{
				double elementLength = getLength(element.name(), depth + 1);
				if (elementLength >= 0.0) { length = Math.max(length, element.delay() + elementLength / element.speed()); }
			}
		}
		return length;
	}

	public static void clear()
	{
		received = false;
		allowed = false;
		openWhenStopped = false;
		recordingState = RecordingState.NONE;
		playbacks = List.of();
		recordings = List.of();
		scenes = List.of();
		settings = List.of();
		ownModifiers = new JsonObject();
	}

	public static void receive(String str)
	{
		JsonObject json = new JsonParser().parse(str).getAsJsonObject();
		received = true;
		allowed = json.get("allowed").getAsBoolean();

		if (allowed)
		{
			recordingState = json.has("recording_state") ? parseState(json.get("recording_state").getAsString()) : RecordingState.NONE;
			recordingTicks = json.has("recording_ticks") ? json.get("recording_ticks").getAsInt() : 0;
			watching = json.get("watching").getAsBoolean();

			playbacks = parseList(json, "playbacks", playbacks, (o) -> new Playback(o.get("id").getAsString(), o.get("name").getAsString(),
					o.get("tick").getAsInt(), o.get("paused").getAsBoolean(), o.get("actors").getAsInt()));
			recordings = parseList(json, "recordings", recordings, (o) -> new Recording(o.get("name").getAsString(), o.get("ticks").getAsLong()));
			scenes = parseList(json, "scenes", scenes, (o) -> new Scene(o.get("name").getAsString(),
					parseList(o, "elements", List.of(), GuiClientData::parseSceneElement)));
			settings = parseList(json, "settings", settings, GuiClientData::parseSetting);
			if (json.has("modifiers")) { ownModifiers = json.getAsJsonObject("modifiers"); }
		}

		Minecraft minecraft = Minecraft.getInstance();
		//? if >=26.2 {
		if (minecraft.gui.screen() instanceof MocapScreen screen)
		//?} elif <26.2 {
		/*if (minecraft.screen instanceof MocapScreen screen)
		*///?}
		{
			screen.onDataReceived();
		}
		//? if >=26.2 {
		else if (openWhenStopped && allowed && recordingState == RecordingState.WAITING_FOR_DECISION && minecraft.gui.screen() == null)
		//?} elif <26.2 {
		/*else if (openWhenStopped && allowed && recordingState == RecordingState.WAITING_FOR_DECISION && minecraft.screen == null)
		*///?}
		{
			//? if >=26.2 {
			minecraft.gui.setScreen(new MocapScreen(MocapScreen.Tab.RECORD));
			//?} elif <26.2 {
			/*minecraft.setScreen(new MocapScreen(MocapScreen.Tab.RECORD));
			*///?}
		}
		openWhenStopped = false;
	}

	private static SceneElement parseSceneElement(JsonObject object)
	{
		return new SceneElement(object.get("name").getAsString(), object.get("delay").getAsDouble(),
				object.get("speed").getAsDouble(), object.has("player") ? object.get("player").getAsString() : "",
				object.has("modifiers") ? object.getAsJsonObject("modifiers") : new JsonObject());
	}

	private static Setting parseSetting(JsonObject object)
	{
		List<String> options = null;
		if (object.has("options"))
		{
			options = new ArrayList<>();
			for (JsonElement option : object.getAsJsonArray("options")) { options.add(option.getAsString()); }
		}

		return new Setting(object.get("group").getAsString(), object.get("name").getAsString(), object.get("value").getAsString(),
				object.get("default").getAsBoolean(), options, object.get("quoted").getAsBoolean(),
				object.has("addon") ? object.get("addon").getAsString() : null, object.has("description") ? object.get("description").getAsString() : null);
	}

	private static RecordingState parseState(String name)
	{
		try { return RecordingState.valueOf(name); }
		catch (IllegalArgumentException e) { return RecordingState.NONE; }
	}

	private static <T> List<T> parseList(JsonObject json, String name, List<T> previous, Function<JsonObject, T> parser)
	{
		JsonArray array = json.getAsJsonArray(name);
		if (array == null) { return previous; }

		List<T> list = new ArrayList<>(array.size());
		for (JsonElement element : array) { list.add(parser.apply(element.getAsJsonObject())); }
		return list;
	}
}
