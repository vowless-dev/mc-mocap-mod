package net.mt1006.mocap.api.v1.extension;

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
	 * Changes the value and saves it.
	 */
	void set(T value);
}
