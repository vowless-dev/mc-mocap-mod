package net.vowless.mocappehkui;

import net.mt1006.mocap.api.v1.MocapAPI;
import net.mt1006.mocap.api.v1.extension.MocapExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Records sizes set with Pehkui or Pehkui Rebuilt and gives them to actors. */
public class MocapPehkui
{
	public static final String MOD_ID = "mocap_pehkui";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static void init()
	{
		MocapAPI.executeAfterInit(() ->
		{
			MocapExtension extension = MocapAPI.registerExtension(MOD_ID, (short)1);
			if (extension == null) { LOGGER.error("Failed to register mocap extension!"); }
			else { extension.registerStateAction(0, PehkuiScales::read, PehkuiScales::fromEntity); }
		});
	}
}
