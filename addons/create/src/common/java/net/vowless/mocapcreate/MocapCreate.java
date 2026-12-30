package net.vowless.mocapcreate;

import net.mt1006.mocap.api.v1.MocapAPI;
import net.mt1006.mocap.api.v1.extension.MocapExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Records on which contraptions of Create players stand and on which seats they sit. */
public class MocapCreate
{
	public static final String MOD_ID = "mocap_create";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static void init()
	{
		MocapAPI.executeAfterInit(() ->
		{
			MocapExtension extension = MocapAPI.registerExtension(MOD_ID, (short)1);
			if (extension == null) { LOGGER.error("Failed to register mocap extension!"); return; }
			var settings = extension.createSettings("create", "Create");
			ContraptionPlayback.replayTrains = settings.addBoolean("replay_trains", true, "Trains drive like in the recording. If disabled, they stay where they are and actors only keep their place on them");
			ContraptionPlayback.syncWithContraption = settings.addBoolean("sync_with_contraption", true, "Actors on a contraption start moving with it as players see it. "
					+ "Players get the start of a contraption a bit later than the server, so without it they see actors move a moment before it");
			extension.registerStateAction(0, (reader, data) -> new ContraptionPosition(reader), ContraptionPosition::fromEntity);
			extension.registerStateAction(1, (reader, data) -> new ContraptionSeat(reader), ContraptionSeat::fromEntity);
			extension.registerStateAction(2, (reader, data) -> new BlockSeat(reader), BlockSeat::fromEntity);
			extension.registerStateAction(3, (reader, data) -> new TrainPose(reader), TrainPose::fromEntity);
		});
	}
}
