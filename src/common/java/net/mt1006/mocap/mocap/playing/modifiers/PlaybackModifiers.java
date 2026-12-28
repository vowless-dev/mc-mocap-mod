package net.mt1006.mocap.mocap.playing.modifiers;

import net.mt1006.mocap.mocap.files.Files;
import net.mt1006.mocap.mocap.files.NameList;
import com.google.gson.JsonObject;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.mt1006.mocap.command.CommandUtils;
import net.mt1006.mocap.api.v1.io.CommandOutput;
import net.mt1006.mocap.api.v1.modifiers.*;
import net.mt1006.mocap.command.io.FullCommandInfo;
import net.mt1006.mocap.mocap.files.SceneFiles;
import net.mt1006.mocap.mocap.settings.AddonSettings;
import net.mt1006.mocap.mocap.settings.Settings;
import net.mt1006.mocap.utils.Utils;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class PlaybackModifiers implements MocapModifiers
{
		public static final PlaybackModifiers DEFAULT = new PlaybackModifiers(null, PlayerSkin.DEFAULT,
			Transformations.EMPTY, PlayerAsEntity.DISABLED, TimeModifiers.DEFAULT, null, false, Map.of());
	private final @Nullable String playerName;
	private final MocapPlayerSkin playerSkin;
	private final MocapTransformations transformations;
	private final MocapPlayerAsEntity playerAsEntity;
	private final MocapTimeModifiers timeModifiers;
	private final @Nullable MocapEntityFilter entityFilter;
	private final boolean hideNametag;
	private final Map<String, String> addonSettings;

	private PlaybackModifiers(@Nullable String playerName, MocapPlayerSkin playerSkin, MocapTransformations transformations,
							  MocapPlayerAsEntity playerAsEntity, MocapTimeModifiers timeModifiers, @Nullable MocapEntityFilter entityFilter, boolean hideNametag,
							  Map<String, String> addonSettings)
	{
		this.playerName = playerName;
		this.playerSkin = playerSkin;
		this.transformations = transformations;
		this.playerAsEntity = playerAsEntity;
		this.timeModifiers = timeModifiers;
		this.entityFilter = entityFilter;
		this.hideNametag = hideNametag;
		this.addonSettings = addonSettings;
	}

		public PlaybackModifiers(SceneFiles.Reader reader)
	{
		this.playerName = reader.readString("player_name");
		this.playerSkin = PlayerSkin.fromObject(reader.readObject("player_skin"));
		this.transformations = Transformations.fromObject(reader.readObject("transformations"));
		this.playerAsEntity = PlayerAsEntity.fromObject(reader.readObject("player_as_entity"));
		this.timeModifiers = TimeModifiers.fromObject(reader.readObject("time"));
		this.entityFilter = EntityFilter.fromString(reader.readString("entity_filter"));
		this.hideNametag = reader.readBoolean("hide_nametag", false);
		this.addonSettings = readAddonSettings(reader.readObject("addon_settings"));
	}

	@Override public @Nullable String getPlayerName()
	{
		return playerName;
	}

		@Override public MocapModifiers withPlayerName(@Nullable String name)
	{
		return new PlaybackModifiers(name, playerSkin, transformations, playerAsEntity, timeModifiers, entityFilter, hideNametag, addonSettings);
	}

	@Override public MocapPlayerSkin getPlayerSkin()
	{
		return playerSkin;
	}

	@Override public MocapModifiers withPlayerSkin(MocapPlayerSkin skin)
	{
		return new PlaybackModifiers(playerName, skin, transformations, playerAsEntity, timeModifiers, entityFilter, hideNametag, addonSettings);
	}

	@Override public MocapTransformations getTransformations()
	{
		return transformations;
	}

	@Override public MocapModifiers withTransformations(MocapTransformations transformations)
	{
		return new PlaybackModifiers(playerName, playerSkin, transformations, playerAsEntity, timeModifiers, entityFilter, hideNametag, addonSettings);
	}

	@Override public MocapPlayerAsEntity getPlayerAsEntity()
	{
		return playerAsEntity;
	}

	@Override public MocapModifiers withPlayerAsEntity(MocapPlayerAsEntity playerAsEntity)
	{
		return new PlaybackModifiers(playerName, playerSkin, transformations, playerAsEntity, timeModifiers, entityFilter, hideNametag, addonSettings);
	}

	@Override public MocapTimeModifiers getTimeModifiers()
	{
		return timeModifiers;
	}

	@Override public MocapModifiers withTimeModifiers(MocapTimeModifiers timeModifiers)
	{
		return new PlaybackModifiers(playerName, playerSkin, transformations, playerAsEntity, timeModifiers, entityFilter, hideNametag, addonSettings);
	}

	@Override public @Nullable MocapEntityFilter getEntityFilter()
	{
		return entityFilter;
	}

	@Override public MocapModifiers withEntityFilter(MocapEntityFilter filter)
	{
		return new PlaybackModifiers(playerName, playerSkin, transformations, playerAsEntity, timeModifiers, filter, hideNametag, addonSettings);
	}

	@Override public boolean getHideNametag()
	{
		return hideNametag;
	}

	@Override public MocapModifiers withHideNametag(boolean hideNametag)
	{
		return new PlaybackModifiers(playerName, playerSkin, transformations, playerAsEntity, timeModifiers, entityFilter, hideNametag, addonSettings);
	}

	@Override public Map<String, String> getAddonSettings()
	{
		return addonSettings;
	}

	@Override public MocapModifiers withAddonSetting(String key, @Nullable String value)
	{
		Map<String, String> newSettings = new TreeMap<>(addonSettings);
		if (value != null) { newSettings.put(key, value); }
		else { newSettings.remove(key); }
		return new PlaybackModifiers(playerName, playerSkin, transformations, playerAsEntity, timeModifiers, entityFilter, hideNametag, Map.copyOf(newSettings));
	}

	private static Map<String, String> readAddonSettings(@Nullable SceneFiles.Reader reader)
	{
		if (reader == null) { return Map.of(); }
		Map<String, String> settings = new HashMap<>();
		reader.json().entrySet().forEach((entry) -> settings.put(entry.getKey(), entry.getValue().getAsString()));
		return Map.copyOf(settings);
	}

	private @Nullable SceneFiles.Writer saveAddonSettings()
	{
		if (addonSettings.isEmpty()) { return null; }
		SceneFiles.Writer writer = new SceneFiles.Writer(new JsonObject());
		new TreeMap<>(addonSettings).forEach(writer::addString);
		return writer;
	}

	@Override public boolean areDefault()
	{
		return playerName == null && playerSkin.getSource() == MocapPlayerSkin.Source.DEFAULT
				&& transformations.areDefault() && !playerAsEntity.isEnabled() && timeModifiers.areDefault()
				&& entityFilter == null && !hideNametag && addonSettings.isEmpty();
	}

	@Override public MocapModifiers mergeWithParent(MocapModifiers parent)
	{
		Map<String, String> mergedSettings = new HashMap<>(parent.getAddonSettings());
		mergedSettings.putAll(addonSettings);
		return new PlaybackModifiers(
				playerName != null ? playerName : parent.getPlayerName(),
				playerSkin.mergeWithParent(parent.getPlayerSkin()),
				transformations.mergeWithParent(parent.getTransformations()),
				playerAsEntity.isEnabled() ? playerAsEntity : parent.getPlayerAsEntity(),
				timeModifiers.mergeWithParent(parent.getTimeModifiers()),
				entityFilter != null ? entityFilter : parent.getEntityFilter(),
				hideNametag || parent.getHideNametag(),
				Map.copyOf(mergedSettings));
	}

		@Override public void save(SceneFiles.Writer writer)
	{
		writer.addString("player_name", playerName);
		writer.addObject("player_skin", playerSkin.save());
		writer.addObject("transformations", transformations.save());
		writer.addObject("player_as_entity", playerAsEntity.save());
		writer.addObject("time", timeModifiers.save());
		writer.addString("entity_filter", entityFilter != null ? entityFilter.save() : null);
		writer.addBoolean("hide_nametag", hideNametag, false);
		writer.addObject("addon_settings", saveAddonSettings());
	}

	@Override public void list(CommandOutput out)
	{
		if (playerName == null) { out.sendSuccess("scenes.element_info.player_name.default"); }
		else { out.sendSuccess("scenes.element_info.player_name.custom", playerName); }

		switch (playerSkin.getSource())
		{
			case DEFAULT:
				out.sendSuccess("scenes.element_info.skin.default");
				break;

			case FROM_PLAYER:
				out.sendSuccess("scenes.element_info.skin.profile", playerSkin.getPath());
				break;

			case FROM_FILE:
				out.sendSuccess("scenes.element_info.skin.file", playerSkin.getPath());
				break;

			case FROM_MINESKIN:
				out.sendSuccess("scenes.element_info.skin.mineskin");
				Component urlComponent = Utils.getOpenUrlComponent(playerSkin.getPath(),
						Component.literal(String.format(Locale.ROOT, "  (§n%s§r)", playerSkin.getPath())));
				out.sendSuccessComponent(urlComponent);
				break;
		}

		transformations.list(out);
		timeModifiers.list(out);

		if (!playerAsEntity.isEnabled()) { out.sendSuccess("scenes.element_info.player_as_entity.disabled"); }
		else { out.sendSuccess("scenes.element_info.player_as_entity.enabled", playerAsEntity.getRawEntityId()); }

		if (entityFilter == null) { out.sendSuccess("scenes.element_info.entity_filter.disabled"); }
		else { out.sendSuccess("scenes.element_info.entity_filter.enabled", entityFilter.save()); }

		if (hideNametag) { out.sendSuccess("scenes.element_info.hide_nametag.enabled"); }
		else { out.sendSuccess("scenes.element_info.hide_nametag.disabled"); }

		new TreeMap<>(addonSettings).forEach((key, value) -> out.sendSuccess("scenes.element_info.addon_setting", key, value));
	}

	@Override public @Nullable MocapModifiers modify(FullCommandInfo info, String propertyName, int propertyNodePos) throws CommandSyntaxException
	{
		switch (propertyName)
		{
			case "hide_nametag":
				try {
					return withHideNametag(info.getBool("hide_nametag"));
				} catch (Exception e) {
					return null;
				}
			case "addon_setting":
				String addon = info.getNode(propertyNodePos + 1), settingName = info.getNode(propertyNodePos + 2);
				AddonSettings.Setting<?> setting = Settings.getAddonSetting(addon, settingName);
				if (setting == null) { return null; }
				if ("inherited".equals(info.getNode(propertyNodePos + 3))) { return withAddonSetting(setting.getKey(), null); }

				String settingValue = setting.valueFromCommand(info);
				return settingValue != null ? withAddonSetting(setting.getKey(), settingValue) : null;

			case "time":
				MocapTimeModifiers newTimeModifiers = timeModifiers.modify(info, propertyNodePos + 1);
				return newTimeModifiers != null ? withTimeModifiers(newTimeModifiers) : null;

			case "transformations":
				MocapTransformations newTransformations = transformations.modify(info, propertyNodePos + 1);
				return newTransformations != null ? withTransformations(newTransformations) : null;

			case "player_name":
				String playerNameType = info.getNode(propertyNodePos + 1);
				//? if <1.20.6 {
				/*if (playerNameType == null) { return null; }
				*///?}
				return switch (playerNameType)
				{
					case "inherited" -> withPlayerName(null);
					case "blank" -> withPlayerName("");
					case "set" -> withPlayerName(info.getString("player_name"));
					//? if >=1.20.6 {
					case null, default -> null;
					//?} elif <1.20.6 {
					/*default -> null;
					*///?}
				};

			case "player_skin":
				MocapPlayerSkin newPlayerSkin = info.getPlayerSkin();
				return newPlayerSkin != null ? withPlayerSkin(newPlayerSkin) : null;

			case "player_as_entity":
				String playerAsEntityMode = info.getNode(propertyNodePos + 1);
				if (playerAsEntityMode == null) { return null; }

				if (playerAsEntityMode.equals("disabled"))
				{
					return withPlayerAsEntity(PlayerAsEntity.DISABLED);
				}
				else if (playerAsEntityMode.equals("enabled"))
				{
					//? if >=1.21.11 {
					String playerAsEntityId = ResourceArgument.getSummonableEntityType(info.ctx, "entity").key().identifier().toString();
					//?} elif <1.21.11 {
					/*String playerAsEntityId = ResourceArgument.getSummonableEntityType(info.ctx, "entity").key().location().toString();
					*///?}

					CompoundTag nbt = CommandUtils.getNbtArgument(info.ctx, "nbt");

					return withPlayerAsEntity(new PlayerAsEntity(playerAsEntityId, nbt != null ? nbt.toString() : null));
				}
				return null;

			case "entity_filter":
				String filterMode = info.getNode(propertyNodePos + 1);
				if (filterMode == null) { return null; }

				if (filterMode.equals("disabled"))
				{
					return withEntityFilter(null);
				}
				else if (filterMode.equals("enabled"))
				{
					String filterStr = info.getString("entity_filter");
					EntityFilter filter = EntityFilter.fromString(filterStr);
					if (filter == null)
					{
						info.sendFailure("failure.entity_filter.failed_to_parse");
						return null;
					}

					return withEntityFilter(filter);
				}
				return null;

			default:
				return null;
		}
	}

	public static boolean checkIfProperPlayerName(CommandOutput out, @Nullable String name)
	{
		if (name == null) { return true; }
		if (NameList.isList(name)) { return Files.check(out, name.substring(Files.NAME_LIST_PREFIX.length())); }

		if (name.length() > 16)
		{
			out.sendFailure("failure.improper_player_name");
			out.sendFailure("failure.improper_player_name.too_long");
			return false;
		}

		if (name.contains(" "))
		{
			out.sendFailure("failure.improper_player_name");
			out.sendFailure("failure.improper_player_name.contains_spaces");
			return false;
		}
		return true;
	}
}
