package net.mt1006.mocap.api.v1.extension;

/**
 * Settings of an extension. Players can change them with {@code /mocap settings addons <id> <name>} and in the menu.
 * They have to be added when the extension is registered, before any world is loaded.
 * Descriptions are sent by the server, so they also work when the player doesn't have the addon.
 * Names can only have characters allowed in mocap file names.
 * @see MocapExtension#createSettings(String, String)
 */
public interface MocapSettings
{
	MocapSetting<Boolean> addBoolean(String name, boolean defaultValue, String description);

	MocapSetting<Integer> addInteger(String name, int defaultValue, String description);

	MocapSetting<Double> addDouble(String name, double defaultValue, String description);

	MocapSetting<String> addString(String name, String defaultValue, String description);

	/** Players can choose between constants of the enum, written in lower case. */
	<T extends Enum<T>> MocapSetting<T> addEnum(String name, T defaultValue, String description);
}
