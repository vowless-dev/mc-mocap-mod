//? if <1.21.4 {
/*package net.mt1006.mocapcomp.emotecraft.test.harness;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

/^* Minimal replacement for the client game test API, which doesn't exist for this version of the game. ^/
public class HarnessRunner implements ClientModInitializer
{
	private static boolean started = false;

	@Override public void onInitializeClient()
	{
		if (System.getProperty("fabric.client.gametest") == null && System.getenv("MOCAP_TEST") == null) { return; }

		ClientTickEvents.END_CLIENT_TICK.register((minecraft) ->
		{
			ClientGameTestContext.onClientTick();
			if (started || minecraft.screen == null || minecraft.getOverlay() != null) { return; }

			started = true;
			Thread thread = new Thread(HarnessRunner::runTests, "Test thread");
			thread.setDaemon(true);
			thread.start();
		});
	}

	private static void runTests()
	{
		int exitCode = 0;
		for (FabricClientGameTest test : FabricLoader.getInstance().getEntrypoints("fabric-client-gametest", FabricClientGameTest.class))
		{
			try { test.runTest(new ClientGameTestContext()); }
			catch (Throwable e)
			{
				e.printStackTrace();
				exitCode = 1;
				break;
			}
		}
		System.out.println("Tests finished with exit code " + exitCode);
		System.out.flush();
		if (exitCode != 0) { Runtime.getRuntime().halt(exitCode); }
		Minecraft.getInstance().execute(() -> Minecraft.getInstance().stop());
	}
}

*///?}