package net.vowless.mocapcurios;

import net.mt1006.mocap.api.v1.MocapAPI;
import net.mt1006.mocap.api.v1.extension.MocapExtension;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Records items worn in Curios slots and puts them on actors. */
@Mod(MocapCurios.MOD_ID)
public class MocapCurios
{
	public static final String MOD_ID = "mocap_curios";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public MocapCurios()
	{
		if (!net.minecraftforge.fml.ModList.get().isLoaded("curios")) { return; }
		MocapAPI.executeAfterInit(() ->
		{
			MocapExtension extension = MocapAPI.registerExtension(MOD_ID, (short)1);
			if (extension == null) { LOGGER.error("Failed to register mocap extension!"); }
			else { extension.registerStateAction(0, (reader, data) -> new WornItems(reader), WornItems::fromEntity); }
		});
	}
}
