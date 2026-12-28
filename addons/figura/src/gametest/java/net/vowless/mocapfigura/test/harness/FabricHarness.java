package net.vowless.mocapfigura.test.harness;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;

//? if >=1.21.4 {
/** Has its own entrypoint, because the test is shared with other loaders and doesn't use the official test API. */
public class FabricHarness implements ClientModInitializer
//?} elif <1.21.4 {
/*public class FabricHarness implements ClientModInitializer
*///?}
{
	@Override public void onInitializeClient()
	{
		//? if >=1.21.4 {
		if (System.getenv("MOCAP_TEST") == null) { return; }
		//?} elif <1.21.4 {
		/*if (System.getProperty("fabric.client.gametest") == null && System.getenv("MOCAP_TEST") == null) { return; }
		*///?}
		ClientTickEvents.END_CLIENT_TICK.register((minecraft) -> HarnessRunner.onTick(minecraft,
				//? if >=1.21.4 {
				() -> FabricLoader.getInstance().getEntrypoints("mocap-figura-test", FabricClientGameTest.class)));
				//?} elif <1.21.4 {
				/*() -> FabricLoader.getInstance().getEntrypoints("fabric-client-gametest", FabricClientGameTest.class)));
				*///?}
	}
}
