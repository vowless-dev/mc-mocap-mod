package net.mt1006.mocap.gui;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Modifiers displayed like settings. They are read from the same JSON as in scene files, where default values are skipped. */
class ModifierRows
{
	static final String MIXED = "…"; // elements of the scene have different values
	private static final String INHERITED = "inherited";
	private static final List<String> SWITCH = List.of("true", "false");
	private final List<GuiClientData.Setting> rows = new ArrayList<>();
	private final JsonObject json;

	private ModifierRows(JsonObject json)
	{
		this.json = json;
	}

	/** @param recording name of the recording if it's an element of a scene, otherwise null */
	static List<GuiClientData.Setting> create(JsonObject json, @Nullable String recording)
	{
		ModifierRows modifiers = new ModifierRows(json);
		modifiers.addAll(recording);
		return modifiers.rows;
	}

	/** Rows for all elements at once. */
	static List<GuiClientData.Setting> createMixed(List<JsonObject> elements)
	{
		List<GuiClientData.Setting> result = new ArrayList<>(create(elements.isEmpty() ? new JsonObject() : elements.get(0), null));
		for (JsonObject element : elements)
		{
			List<GuiClientData.Setting> other = create(element, null);
			for (int i = 0; i < result.size(); i++)
			{
				GuiClientData.Setting row = result.get(i);
				if (row.value().equals(other.get(i).value())) { continue; }
				result.set(i, new GuiClientData.Setting(row.group(), row.name(), MIXED, false, row.options(), row.quoted(), row.addon(), row.description()));
			}
		}
		return result;
	}

	private void addAll(@Nullable String recording)
	{
		if (recording != null) { add("element", "recording", recording, recording, null); }

		add("time", "start_delay", get("0", "time", "start_delay"), "0", null);
		add("time", "wait_on_start", get("0", "time", "wait_on_start"), "0", null);
		add("time", "wait_on_end", get("0", "time", "wait_on_end"), "0", null);
		add("time", "speed", get("1", "time", "speed"), "1", null);
		add("time", "loop", get("false", "time", "loop"), "false", SWITCH);
		add("time", "wait_for_parent_end", get("true", "time", "wait_for_parent_end"), "true", SWITCH);

		add("position", "offset", get("0 0 0", "transformations", "offset"), "0 0 0", null);
		add("position", "rotation", get("0", "transformations", "rotation"), "0", null);
		add("position", "mirror", get("none", "transformations", "mirror"), "none", List.of("none", "x", "z", "xz"));
		add("position", "player_scale", get("1", "transformations", "scale", "player_scale"), "1", null);
		add("position", "scene_scale", get("1", "transformations", "scale", "scene_scale"), "1", null);

		String name = get(null, "player_name"), skinSource = get("", "player_skin", "skin_source"), skinPath = get("", "player_skin", "skin_path");
		add("player", "player_name", name != null ? name : "", "", null);
		add("player", "blank_name", String.valueOf("".equals(name)), "false", SWITCH);
		add("player", "hide_nametag", get("false", "hide_nametag"), "false", SWITCH);
		for (String source : List.of("from_player", "from_file", "from_mineskin"))
		{
			add("player", "skin_" + source, skinSource.equals(source) ? skinPath : "", "", null);
		}
		add("player", "play_as_entity", (get("", "player_as_entity", "id") + " " + get("", "player_as_entity", "nbt")).trim(), "", null);
		add("player", "entity_filter", get("", "entity_filter"), "", null);

		add("position_config", "round_block_pos", get("false", "transformations", "config", "round_block_pos"), "false", SWITCH);
		add("position_config", "recording_center", get("auto", "transformations", "config", "recording_center"), "auto",
				List.of("auto", "block_center", "block_corner", "actual"));
		add("position_config", "scene_center", get("common_first", "transformations", "config", "scene_center", "type"), "common_first",
				List.of("common_first", "common_last", "individual"));
		add("position_config", "scene_center_element", get("", "transformations", "config", "scene_center", "specific_str"), "", null);
		add("position_config", "center_offset", get("0 0 0", "transformations", "config", "center_offset"), "0 0 0", null);

		for (GuiClientData.Setting setting : GuiClientData.settings)
		{
			if (setting.addon() == null) { continue; }
			String addon = setting.group().substring(setting.group().indexOf(' ') + 1);
			boolean isText = setting.options() == null;
			String inherited = isText ? "" : INHERITED;

			List<String> options = null;
			if (!isText)
			{
				options = new ArrayList<>(setting.options());
				options.add(INHERITED);
			}
			String value = get(inherited, "addon_settings", addon + "." + setting.name());
			rows.add(new GuiClientData.Setting(setting.group(), setting.name(), value, value.equals(inherited), options,
					setting.quoted(), setting.addon(), setting.description()));
		}
	}

	private void add(String group, String name, String value, String defaultValue, @Nullable List<String> options)
	{
		rows.add(new GuiClientData.Setting(group, name, value, value.equals(defaultValue), options, false, null,
				Component.translatable("mocap.gui.modifier." + name).getString()));
	}

	private String get(@Nullable String defaultValue, String... path)
	{
		JsonElement element = json;
		for (String key : path)
		{
			element = element instanceof JsonObject object ? object.get(key) : null;
			if (element == null) { return defaultValue; }
		}

		if (!(element instanceof JsonArray array)) { return shorten(element); }
		List<String> numbers = new ArrayList<>();
		array.forEach((number) -> numbers.add(shorten(number)));
		return String.join(" ", numbers);
	}

	private static String shorten(JsonElement element)
	{
		String str = element.getAsString();
		boolean isNumber = element.getAsJsonPrimitive().isNumber();
		return isNumber && str.endsWith(".0") ? str.substring(0, str.length() - 2) : str;
	}

	/** Returns the last part of "/mocap scenes modify" or "/mocap playback modifiers set", or null if there is nothing to change. */
	static @Nullable String getCommand(GuiClientData.Setting row, String newValue)
	{
		String value = newValue.trim();
		if (value.equals(MIXED)) { return null; }

		if (row.addon() != null)
		{
			String addon = row.group().substring(row.group().indexOf(' ') + 1);
			String argument = value.isEmpty() || value.equals(INHERITED) ? INHERITED : (row.quoted() ? StringArgumentType.escapeIfRequired(value) : value);
			return "addon_setting " + addon + " " + row.name() + " " + argument;
		}

		return switch (row.name())
		{
			case "recording" -> value.isEmpty() ? null : "subscene_name " + StringArgumentType.escapeIfRequired(value);
			case "offset", "rotation" -> "transformations " + row.name() + " " + orDefault(value, row.name().equals("offset") ? "0 0 0" : "0");
			case "mirror" -> "transformations mirror " + value;
			case "player_scale" -> "transformations scale of_player " + orDefault(value, "1");
			case "scene_scale" -> "transformations scale of_scene " + orDefault(value, "1");
			case "round_block_pos", "recording_center", "scene_center" -> "transformations config " + row.name() + " " + value;
			case "scene_center_element" -> "transformations config scene_center "
					+ (value.isEmpty() ? "common_first" : "common_specific " + StringArgumentType.escapeIfRequired(value));
			case "center_offset" -> "transformations config center_offset " + orDefault(value, "0 0 0");
			case "player_name" -> "player_name " + (value.isEmpty() ? INHERITED : "set " + StringArgumentType.escapeIfRequired(value));
			case "blank_name" -> "player_name " + (value.equals("true") ? "blank" : INHERITED);
			case "hide_nametag" -> "hide_nametag " + value;
			case "skin_from_player", "skin_from_file", "skin_from_mineskin" ->
					"player_skin " + (value.isEmpty() ? "default" : row.name().substring("skin_".length()) + " " + value);
			case "play_as_entity" -> "player_as_entity " + (value.isEmpty() ? "disabled" : "enabled " + value);
			case "entity_filter" -> "entity_filter " + (value.isEmpty() ? "disabled" : "enabled " + value);
			default -> "time " + row.name() + " " + orDefault(value, row.name().equals("speed") ? "1" : "0");
		};
	}

	private static String orDefault(String value, String defaultValue)
	{
		return value.isEmpty() ? defaultValue : value;
	}
}
