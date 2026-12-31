package net.vowless.mocapdoabarrelroll;

import net.mt1006.mocap.api.v1.MocapAPI;
import net.mt1006.mocap.api.v1.extension.MocapExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Records the roll of players flying with Do a Barrel Roll and gives it to actors. */
public class MocapDoaBarrelRoll
{
	public static final String MOD_ID = "mocap_do_a_barrel_roll";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static void init()
	{
		MocapAPI.executeAfterInit(() ->
		{
			MocapExtension extension = MocapAPI.registerExtension(MOD_ID, (short)1);
			if (extension == null) { LOGGER.error("Failed to register mocap extension!"); }
			else { extension.registerStateAction(0, RollState::read, RollState::fromEntity); }
		});
	}
}
