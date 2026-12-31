package net.vowless.mocapspellengine;

import net.mt1006.mocap.api.v1.MocapAPI;
import net.mt1006.mocap.api.v1.extension.MocapExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Records spells of Spell Engine and casts them with actors. */
public class MocapSpellEngine
{
	public static final String MOD_ID = "mocap_spell_engine";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static @org.jetbrains.annotations.Nullable MocapExtension extension = null;

	public static void init()
	{
		MocapAPI.executeAfterInit(() ->
		{
			extension = MocapAPI.registerExtension(MOD_ID, (short)1);
			if (extension == null) { LOGGER.error("Failed to register mocap extension!"); }
			else { extension.registerAction(0, (reader, data) -> new SpellSignal(reader)); }
		});
	}
}
