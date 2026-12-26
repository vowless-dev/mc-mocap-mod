package net.mt1006.mocap.mocap.settings;

import net.mt1006.mocap.api.v1.extension.MocapSetting;
import net.mt1006.mocap.api.v1.extension.MocapSettings;
import net.mt1006.mocap.api.v1.extension.actions.MocapBasicActionContext;
import net.mt1006.mocap.api.v1.io.CommandOutput;
import net.mt1006.mocap.command.io.FullCommandInfo;
import net.mt1006.mocap.mocap.files.Files;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/** Section of the "addons" category with settings of a single extension. */
public class AddonSettings implements MocapSettings
{
	public static final String CATEGORY = "addons";
	public final String id;
	public final String title;
	private final SettingFields fields;
	private final Map<String, Setting<?>> settings = new LinkedHashMap<>();

	AddonSettings(String id, String title, SettingFields fields)
	{
		this.id = id;
		this.title = title;
		this.fields = fields;
	}

	public Collection<Setting<?>> getSettings()
	{
		return settings.values();
	}

	public @Nullable Setting<?> getSetting(String name)
	{
		return settings.get(name);
	}

	@Override public MocapSetting<Boolean> addBoolean(String name, boolean defaultValue, String description)
	{
		return add(new SettingFields.BooleanField(name, defaultValue), description);
	}

	@Override public MocapSetting<Integer> addInteger(String name, int defaultValue, String description)
	{
		return add(new SettingFields.IntegerField(name, defaultValue), description);
	}

	@Override public MocapSetting<Double> addDouble(String name, double defaultValue, String description)
	{
		return add(new SettingFields.DoubleField(name, defaultValue), description);
	}

	@Override public MocapSetting<String> addString(String name, String defaultValue, String description)
	{
		return add(new SettingFields.StringField(name, defaultValue), description);
	}

	@Override public <T extends Enum<T>> MocapSetting<T> addEnum(String name, T defaultValue, String description)
	{
		return add(new SettingFields.EnumField<>(name, defaultValue), description);
	}

	private <T> MocapSetting<T> add(SettingFields.Field<T> field, String description)
	{
		checkName(field.name);
		if (settings.containsKey(field.name)) { throw new IllegalArgumentException("Setting already exists: " + field.name); }

		Setting<T> setting = new Setting<>(id + "." + field.name, field, description);
		fields.addAddonField(CATEGORY + "." + setting.key, field);
		settings.put(field.name, setting);
		return setting;
	}

	static void checkName(String name)
	{
		if (!Files.checkIfProperName(CommandOutput.DUMMY, name)) { throw new IllegalArgumentException("Improper name: " + name); }
	}

	public static class Setting<T> implements MocapSetting<T>
	{
		private final String key;
		public final SettingFields.Field<T> field;
		public final String description;

		private Setting(String key, SettingFields.Field<T> field, String description)
		{
			this.key = key;
			this.field = field;
			this.description = description;
		}

		@Override public String getName()
		{
			return field.name;
		}

		@Override public T get()
		{
			return field.val;
		}

		@Override public T get(MocapBasicActionContext ctx)
		{
			String value = ctx.getModifiers().getAddonSettings().get(key);
			if (value == null) { return get(); }
			try { return field.parseFromString(value); }
			catch (Exception e) { return get(); } // e.g. from another version of the addon
		}

		/** @return unique name, used in scene files */
		public String getKey()
		{
			return key;
		}

		public @Nullable String valueFromCommand(FullCommandInfo info)
		{
			T value = field.parseFromCommand(info);
			return value != null ? field.valToString(value) : null;
		}

		@Override public void set(T value)
		{
			field.set(value);
			Settings.save();
		}
	}
}
