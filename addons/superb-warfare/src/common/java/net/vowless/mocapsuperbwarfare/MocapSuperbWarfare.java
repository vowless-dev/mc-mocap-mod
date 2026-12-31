package net.vowless.mocapsuperbwarfare;

import net.mt1006.mocap.api.v1.MocapAPI;
import net.mt1006.mocap.api.v1.extension.MocapExtension;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Records shots of Superb Warfare guns, actors fire real bullets. */
public class MocapSuperbWarfare
{
	public static final String MOD_ID = "mocap_superb_warfare";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static @Nullable MocapExtension extension = null;

	public static void init()
	{
		MocapAPI.executeAfterInit(() ->
		{
			extension = MocapAPI.registerExtension(MOD_ID, (short)1);
			if (extension == null) { LOGGER.error("Failed to register mocap extension!"); return; }
			GunPlayback.bulletsHurt = extension.createSettings("superb_warfare", "Superb Warfare")
					.addBoolean("bullets_hurt", true, "Bullets of actors hurt mobs and players");
			extension.registerAction(0, (reader, data) -> new GunAction(reader));
		});
	}
}
