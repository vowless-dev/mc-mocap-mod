//? if <1.21.4 {
/*package net.vowless.mocapessential.test.harness;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;

public class FabricHarness implements ClientModInitializer
{
	@Override public void onInitializeClient()
	{
		if (System.getProperty("fabric.client.gametest") == null && System.getenv("MOCAP_TEST") == null) { return; }
		ClientTickEvents.END_CLIENT_TICK.register((minecraft) -> HarnessRunner.onTick(minecraft,
				() -> FabricLoader.getInstance().getEntrypoints("fabric-client-gametest", FabricClientGameTest.class)));
	}
}

*///?}