package net.mt1006.mocap.mocap.settings;

import net.mt1006.mocap.api.v1.controller.config.*;
import net.mt1006.mocap.command.io.FullCommandInfo;
import net.mt1006.mocap.mocap.playing.modifiers.EntityFilter;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public class Settings
{
	private static final SettingFields fields = new SettingFields();
	private static final SettingGroups groups = new SettingGroups();
	private static final Map<String, AddonSettings> addonGroups = new LinkedHashMap<>();

	private static final SettingGroups.Group RECORDING = groups.add("recording");
	private static final SettingGroups.Group PLAYBACK = groups.add("playback");
	private static final SettingGroups.Group ADVANCED = groups.add("advanced");

	static final SettingFields.EntityFilterField TRACK_ENTITIES = RECORDING.add(fields.add("track_entities", EntityFilter.fromString("@vehicles;@projectiles;@items")));
	static final SettingFields.BooleanField PREVENT_TRACKING_PLAYED_ENTITIES = RECORDING.add(fields.add("prevent_tracking_played_entities", true));
	static final SettingFields.DoubleField ENTITY_TRACKING_DISTANCE = RECORDING.add(fields.add("entity_tracking_distance", 128.0));
	static final SettingFields.EnumField<MocapOnDeath> ON_DEATH = RECORDING.add(fields.add("on_death", MocapOnDeath.END_RECORDING));
	static final SettingFields.EnumField<MocapOnChangeDimension> ON_CHANGE_DIMENSION = RECORDING.add(fields.add("on_change_dimension", MocapOnChangeDimension.CONTINUE_RECORDING));
	public static final SettingFields.BooleanField START_INSTANTLY = RECORDING.add(fields.add("start_instantly", true));
	static final SettingFields.BooleanField ASSIGN_DIMENSION = RECORDING.add(fields.add("assign_dimension", true));
	static final SettingFields.EnumField<MocapAssignProfile> ASSIGN_PROFILE = RECORDING.add(fields.add("assign_profile", MocapAssignProfile.FULL));
	static final SettingFields.BooleanField CHAT_RECORDING = RECORDING.add(fields.add("chat_recording", true));
	public static final SettingFields.BooleanField TRACK_EXPLOSIONS = RECORDING.add(fields.add("track_explosions", true));
	public static final SettingFields.BooleanField RECORD_BLOCK_DATA = RECORDING.add(fields.add("record_block_data", true));
	public static final SettingFields.BooleanField RECORD_BLOCK_EFFECTS = RECORDING.add(fields.add("record_block_effects", true));
	public static final SettingFields.DoubleField BLOCK_TRACKING_DISTANCE = RECORDING.add(fields.add("block_tracking_distance", 0.0));
	public static final SettingFields.BooleanField RECORD_VOICE = RECORDING.add(fields.add("record_voice", true));
	public static final SettingFields.BooleanField SHOW_TIMER = RECORDING.add(fields.add("show_timer", false));

	public static final SettingFields.DoubleField PLAYBACK_SPEED = PLAYBACK.add(fields.add("playback_speed", 1.0));
	static final SettingFields.EntityFilterField PLAY_ENTITIES = PLAYBACK.add(fields.add("play_entities", EntityFilter.fromString("*")));
	static final SettingFields.BooleanField CAN_PUSH_ENTITIES = PLAYBACK.add(fields.add("can_push_entities", true));
	static final SettingFields.EnumField<MocapEntitiesAfterPlayback> ENTITIES_AFTER_PLAYBACK = PLAYBACK.add(fields.add("entities_after_playback", MocapEntitiesAfterPlayback.REMOVE));
	static final SettingFields.BooleanField BLOCK_ACTIONS_PLAYBACK = PLAYBACK.add(fields.add("block_actions_playback", true));
	static final SettingFields.BooleanField BLOCK_INITIALIZATION = PLAYBACK.add(fields.add("block_initialization", true));
	public static final SettingFields.BooleanField PLAY_BLOCK_DATA = PLAYBACK.add(fields.add("play_block_data", true));
	static final SettingFields.BooleanField BLOCK_ALLOW_SCALED = PLAYBACK.add(fields.add("block_allow_scaled", false));
	static final SettingFields.BooleanField DROP_FROM_BLOCKS = PLAYBACK.add(fields.add("drop_from_blocks", false));
	static final SettingFields.BooleanField START_AS_RECORDED = PLAYBACK.add(fields.add("start_as_recorded", true));
	static final SettingFields.BooleanField CHAT_PLAYBACK = PLAYBACK.add(fields.add("chat_playback", true));
	static final SettingFields.BooleanField INVULNERABLE_PLAYBACK = PLAYBACK.add(fields.add("invulnerable_playback", true));
	public static final SettingFields.BooleanField HURT_BY_PLAYERS = PLAYBACK.add(fields.add("hurt_by_players", true));
	public static final SettingFields.EnumField<MocapDimensionSource> DIMENSION_SOURCE = PLAYBACK.add(fields.add("dimension_source", MocapDimensionSource.ASSIGNED_OR_CURRENT));
	static final SettingFields.EnumField<MocapPlayerNameHandling> PLAYER_NAME_HANDLING = PLAYBACK.add(fields.add("player_name_handling", MocapPlayerNameHandling.IGNORE_CASING));
	static final SettingFields.DoubleField HIT_RANGE = PLAYBACK.add(fields.add("hit_range", 1.0));
	public static final SettingFields.BooleanField KNOCKBACK = PLAYBACK.add(fields.add("knockback", true));
	public static final SettingFields.BooleanField JUMP_OVER_OBSTACLES = PLAYBACK.add(fields.add("jump_over_obstacles", false));
	public static final SettingFields.BooleanField DROP_ITEMS_ON_DEATH = PLAYBACK.add(fields.add("drop_items_on_death", false));
	public static final SettingFields.DoubleField ACTOR_HEALTH = PLAYBACK.add(fields.add("actor_health", 0.0));
	public static final SettingFields.BooleanField STEP_SOUNDS = PLAYBACK.add(fields.add("step_sounds", true));
	public static final SettingFields.BooleanField PICKUP_ANIMATION = PLAYBACK.add(fields.add("pickup_animation", true));
	public static final SettingFields.BooleanField CAN_PICK_UP_ITEMS = PLAYBACK.add(fields.add("can_pick_up_items", false));
	public static final SettingFields.BooleanField PLAY_VOICE = PLAYBACK.add(fields.add("play_voice", true));
	public static final SettingFields.DoubleField VOICE_DISTANCE = PLAYBACK.add(fields.add("voice_distance", 0.0));
	public static final SettingFields.BooleanField SHOW_VOICE_ICON = PLAYBACK.add(fields.add("show_voice_icon", true));
	public static final SettingFields.BooleanField VOICE_VIBRATIONS = PLAYBACK.add(fields.add("voice_vibrations", true));
	public static final SettingFields.DoubleField VOICE_VIBRATIONS_THRESHOLD = PLAYBACK.add(fields.add("voice_vibrations_threshold", -50.0));
	public static final SettingFields.DoubleField VOICE_VIBRATIONS_COOLDOWN = PLAYBACK.add(fields.add("voice_vibrations_cooldown", 1.0));
	public static final SettingFields.BooleanField DEDUPLICATE_ENTITIES = PLAYBACK.add(fields.add("deduplicate_entities", false));
	public static final SettingFields.BooleanField HIDE_RECORDED_ENTITIES = PLAYBACK.add(fields.add("hide_recorded_entities", true));
	public static final SettingFields.BooleanField HIDE_NAMETAGS = PLAYBACK.add(fields.add("hide_nametags", false));
	public static final SettingFields.BooleanField HIDE_CAPES = PLAYBACK.add(fields.add("hide_capes", false));

	public static final SettingFields.DoubleField FLUENT_MOVEMENTS = ADVANCED.add(fields.add("fluent_movements", 32.0));
	public static final SettingFields.DoubleField MAX_FLOAT_POS_VALUE = ADVANCED.add(fields.add("max_float_pos_value", 1024.0));
	//public static final SettingFields.BooleanField PRECISE_ROTATION_RECORDING = ADVANCED.add(fields.add("precise_rotation_recording", true));
	//public static final SettingFields.BooleanField PRECISE_ROTATION_PLAYBACK = ADVANCED.add(fields.add("precise_rotation_playback", false)); //TODO: restore?
	public static final SettingFields.BooleanField ALLOW_MINESKIN_REQUESTS = ADVANCED.add(fields.add("allow_mineskin_requests", true));
	public static final SettingFields.BooleanField PREVENT_SAVING_ENTITIES = ADVANCED.add(fields.add("prevent_saving_entities", true));
	public static final SettingFields.BooleanField USE_CREATIVE_GAME_MODE = ADVANCED.add(fields.add("use_creative_game_mode", false));
	public static final SettingFields.BooleanField PLAYER_PHYSICS = ADVANCED.add(fields.add("player_physics", true));
	public static final SettingFields.BooleanField ALLOW_EVERYONE = ADVANCED.add(fields.add("allow_everyone", false));
	public static final SettingFields.BooleanField ALLOW_GHOSTS = ADVANCED.add(fields.add("allow_ghosts", true));
	public static final SettingFields.BooleanField EXPERIMENTAL_RELEASE_WARNING = ADVANCED.add(fields.add("experimental_release_warning", true));
	public static final SettingFields.BooleanField PRETTY_SCENE_FILES = ADVANCED.add(fields.add("pretty_scene_files", true));
	public static final SettingFields.BooleanField SHOW_TIPS = ADVANCED.add(fields.add("show_tips", true));
	public static final SettingFields.BooleanField QUICK_DISCARD = ADVANCED.add(fields.add("quick_discard", true));
	public static final SettingFields.EnumField<RequiredExtensions> REQUIRED_EXTENSIONS = ADVANCED.add(fields.add("required_extensions", RequiredExtensions.LET_EXTENSION_DECIDE));
	static final SettingFields.EnumField<MocapNbtRecordingMode> NBT_RECORDING_MODE = ADVANCED.add(fields.add("nbt_recording_mode", MocapNbtRecordingMode.FILTERED));
	public static final SettingFields.BooleanField USE_AUTHLIB_SERVICES = ADVANCED.add(fields.add("use_authlib_services", false));

	public static void save()
	{
		fields.save();
	}

	public static void load()
	{
		fields.load();
	}

	public static void unload()
	{
		fields.unload();
	}

	public static Collection<SettingFields.Field<?>> getFields()
	{
		return fields.fieldMap.values();
	}

	public static @Nullable SettingFields.Field<?> getField(String name)
	{
		return fields.fieldMap.get(name);
	}

	public static Collection<SettingGroups.Group> getGroups()
	{
		return groups.groupMap.values();
	}

	public static @Nullable SettingGroups.Group getGroup(String name)
	{
		return groups.groupMap.get(name);
	}

	public static AddonSettings addAddonGroup(String id, String title)
	{
		AddonSettings.checkName(id);
		if (addonGroups.containsKey(id)) { throw new IllegalArgumentException("Settings already exist: " + id); }

		AddonSettings group = new AddonSettings(id, title, fields);
		addonGroups.put(id, group);
		return group;
	}

	public static Collection<AddonSettings> getAddonGroups()
	{
		return addonGroups.values();
	}

	/** @param namePos position of the command node with name of the setting */
	private static @Nullable AddonSettings.Setting<?> getAddonSetting(FullCommandInfo info, int namePos)
	{
		if (!AddonSettings.CATEGORY.equals(info.getNode(namePos - 2))) { return null; }
		return getAddonSetting(info.getNode(namePos - 1), info.getNode(namePos));
	}

	public static @Nullable AddonSettings.Setting<?> getAddonSetting(@Nullable String addon, @Nullable String name)
	{
		AddonSettings group = addonGroups.get(addon);
		return group != null ? group.getSetting(name) : null;
	}

	public static boolean list(FullCommandInfo info)
	{
		info.sendSuccess("settings.list");
		getFields().forEach((f) -> info.sendSuccessComponent(f.getInfo(info)));
		return true;
	}

	public static boolean info(FullCommandInfo info)
	{
		String settingName = info.getNode(-1);
		if (settingName == null)
		{
			info.sendFailure("error.unable_to_get_argument");
			return false;
		}

		AddonSettings.Setting<?> addonSetting = getAddonSetting(info, -1);
		SettingFields.Field<?> field = addonSetting != null ? addonSetting.field : fields.fieldMap.get(settingName);
		if (field == null)
		{
			info.sendFailure("settings.error");
			return false;
		}

		info.sendSuccess("settings.info.name", settingName);
		info.sendSuccess("settings.info.about", addonSetting != null ? addonSetting.description : info.getTranslatableComponent("settings.info.about." + settingName));
		field.printValues(info);
		return true;
	}

	public static boolean set(FullCommandInfo info)
	{
		String settingName = info.getNode(-2);
		if (settingName == null)
		{
			info.sendFailure("error.unable_to_get_argument");
			return false;
		}

		AddonSettings.Setting<?> addonSetting = getAddonSetting(info, -2);
		SettingFields.Field<?> field = addonSetting != null ? addonSetting.field : fields.fieldMap.get(settingName);
		if (field == null)
		{
			info.sendFailure("settings.error");
			return false;
		}

		String oldValue = field.valToString();
		if (!field.fromCommand(info)) { return false; }

		String newValue = field.valToString();
		oldValue = oldValue.isEmpty() ? "[empty]" : oldValue;
		newValue = newValue.isEmpty() ? "[empty]" : newValue;

		if (oldValue.equals(newValue)) { info.sendSuccess("settings.set.success.not_changed", newValue); }
		else { info.sendSuccess("settings.set.success.changed", oldValue, newValue); }
		save();
		return true;
	}
}
