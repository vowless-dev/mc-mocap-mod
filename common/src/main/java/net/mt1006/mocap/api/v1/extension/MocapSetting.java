package net.mt1006.mocap.api.v1.extension;

import net.mt1006.mocap.api.v1.extension.actions.MocapBasicActionContext;

/**
 * Setting of an extension. It's saved together with other mocap settings, separately for every world.
 * @see MocapSettings
 */
public interface MocapSetting<T>
{
	/**
	 * @return name used in commands
	 */
	String getName();

	/**
	 * @return current value, or the default one if no world is loaded
	 */
	T get();

	/**
	 * @param ctx context of a played recording
	 * @return value for this recording. Players can change it for a single playback or an element of a scene,
	 *         otherwise it's the current value of the setting.
	 */
	T get(MocapBasicActionContext ctx);

	/**
	 * Changes the value and saves it.
	 */
	void set(T value);
}
