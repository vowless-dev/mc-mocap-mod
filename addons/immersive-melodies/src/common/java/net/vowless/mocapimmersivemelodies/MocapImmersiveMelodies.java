package net.vowless.mocapimmersivemelodies;

import net.mt1006.mocap.api.v1.MocapAPI;
import net.mt1006.mocap.api.v1.extension.MocapExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Makes actors play songs on Immersive Melodies instruments from the same point as in the recording. */
public class MocapImmersiveMelodies
{
	public static final String MOD_ID = "mocap_immersive_melodies";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static void init()
	{
		MocapAPI.executeAfterInit(() ->
		{
			MocapExtension extension = MocapAPI.registerExtension(MOD_ID, (short)1);
			if (extension == null) { LOGGER.error("Failed to register mocap extension!"); }
			else { extension.registerStateAction(0, MelodyState::read, MelodyState::fromEntity); }
		});
	}
}
