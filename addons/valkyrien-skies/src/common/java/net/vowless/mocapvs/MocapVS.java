package net.vowless.mocapvs;

import net.mt1006.mocap.api.v1.MocapAPI;
import net.mt1006.mocap.api.v1.extension.MocapExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Records on which ships of Valkyrien Skies players stand and how these ships move. */
public class MocapVS
{
	public static final String MOD_ID = "mocap_valkyrien_skies";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static void init()
	{
		MocapAPI.executeAfterInit(() ->
		{
			MocapExtension extension = MocapAPI.registerExtension(MOD_ID, (short)1);
			if (extension == null) { LOGGER.error("Failed to register mocap extension!"); return; }
			ShipPlayback.replayShips = extension.createSettings("valkyrien_skies", "Valkyrien Skies")
					.addBoolean("replay_ships", true, "Ships move like in the recording. If disabled, they stay where they are and actors only keep their place on them");
			extension.registerStateAction(0, (reader, data) -> new ShipPose(reader), ShipPose::fromEntity);
			extension.registerStateAction(1, (reader, data) -> new ShipPosition(reader), ShipPosition::fromEntity);
		});
	}
}
