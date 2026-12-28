package net.vowless.mocapcarryon;

import net.mt1006.mocap.api.v1.MocapAPI;
import net.mt1006.mocap.api.v1.extension.MocapExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Records what players carry with Carry On and shows it on actors. */
public class MocapCarryOn
{
	public static final String MOD_ID = "mocap_carry_on";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static void init()
	{
		MocapAPI.executeAfterInit(() ->
		{
			MocapExtension extension = MocapAPI.registerExtension(MOD_ID, (short)1);
			if (extension == null) { LOGGER.error("Failed to register mocap extension!"); }
			else { extension.registerStateAction(0, (reader, data) -> new CarriedObject(reader), CarriedObject::fromEntity); }
		});
	}
}
