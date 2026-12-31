package net.vowless.mocapvivecraft;

import net.mt1006.mocap.api.v1.MocapAPI;
import net.mt1006.mocap.api.v1.extension.MocapExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Records the VR pose of Vivecraft players (head and hands) and gives it to actors. */
public class MocapVivecraft
{
	public static final String MOD_ID = "mocap_vivecraft";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static void init()
	{
		MocapAPI.executeAfterInit(() ->
		{
			MocapExtension extension = MocapAPI.registerExtension(MOD_ID, (short)1);
			if (extension == null) { LOGGER.error("Failed to register mocap extension!"); }
			else { extension.registerStateAction(0, VRState::read, VRState::fromEntity); }
		});
	}
}
