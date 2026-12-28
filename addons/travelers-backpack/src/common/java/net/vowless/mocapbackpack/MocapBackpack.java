package net.vowless.mocapbackpack;

import net.mt1006.mocap.api.v1.MocapAPI;
import net.mt1006.mocap.api.v1.extension.MocapExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Records backpacks of Traveler's Backpack and shows them on actors. */
public class MocapBackpack
{
	public static final String MOD_ID = "mocap_travelers_backpack";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	static BackpackAccess access;

	public static void init(BackpackAccess access)
	{
		MocapBackpack.access = access;
		MocapAPI.executeAfterInit(() ->
		{
			MocapExtension extension = MocapAPI.registerExtension(MOD_ID, (short)1);
			if (extension == null) { LOGGER.error("Failed to register mocap extension!"); }
			else { extension.registerStateAction(0, (reader, data) -> new WornBackpack(reader), WornBackpack::fromEntity); }
		});
	}
}
