package net.vowless.mocapwoodwalkers;

import net.mt1006.mocap.api.v1.MocapAPI;
import net.mt1006.mocap.api.v1.extension.MocapExtension;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Records morphs of Woodwalkers and shows them on actors. Remorphed uses Woodwalkers for morphing, so it works too. */
public class MocapWoodwalkers
{
	public static final String MOD_ID = "mocap_woodwalkers";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static @Nullable MocapExtension extension = null;

	public static void init()
	{
		MocapAPI.executeAfterInit(() ->
		{
			extension = MocapAPI.registerExtension(MOD_ID, (short)1);
			if (extension == null) { LOGGER.error("Failed to register mocap extension!"); }
			else
			{
				extension.registerStateAction(0, (reader, data) -> new Morph(reader), Morph::fromEntity);
				extension.registerAction(1, (reader, data) -> new MorphSound(reader));
				extension.registerAction(2, (reader, data) -> new MorphEvent(reader));
				extension.registerAction(3, (reader, data) -> new MorphParticles(reader));
			}
		});
	}
}
