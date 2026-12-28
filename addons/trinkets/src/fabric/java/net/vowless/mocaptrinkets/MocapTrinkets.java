//? if <26.1 {
/*package net.vowless.mocaptrinkets;

import net.fabricmc.api.ModInitializer;
import net.mt1006.mocap.api.v1.MocapAPI;
import net.mt1006.mocap.api.v1.extension.MocapExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/^* Records items worn in slots of Trinkets and puts them on actors. ^/
public class MocapTrinkets implements ModInitializer
{
	public static final String MOD_ID = "mocap_trinkets";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override public void onInitialize()
	{
		if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("trinkets")) { return; }
		MocapAPI.executeAfterInit(() ->
		{
			MocapExtension extension = MocapAPI.registerExtension(MOD_ID, (short)1);
			if (extension == null) { LOGGER.error("Failed to register mocap extension!"); }
			else { extension.registerStateAction(0, (reader, data) -> new WornItems(reader), WornItems::fromEntity); }
		});
	}
}

*///?}