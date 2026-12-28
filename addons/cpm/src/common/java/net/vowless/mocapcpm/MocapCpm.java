package net.vowless.mocapcpm;

import net.mt1006.mocap.api.v1.MocapAPI;
import net.mt1006.mocap.api.v1.extension.MocapExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Records models of players from Customizable Player Models and shows them on actors. */
public class MocapCpm
{
	public static final String MOD_ID = "mocap_cpm";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static void init()
	{
		MocapAPI.executeAfterInit(() ->
		{
			MocapExtension extension = MocapAPI.registerExtension(MOD_ID, (short)1);
			if (extension == null) { LOGGER.error("Failed to register mocap extension!"); }
			else
			{
				for (CpmState.Type type : CpmState.Type.values())
				{
					extension.registerStateAction(type.ordinal(), (reader, data) -> CpmState.read(type, reader), (entity) -> CpmState.fromEntity(type, entity));
				}
			}
		});
	}
}
