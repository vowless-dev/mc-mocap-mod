package net.vowless.mocapwoodwalkers.test.harness;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
//? if <1.21.4 {
/*import net.fabricmc.loader.api.FabricLoader;
*///?}
import net.minecraft.client.Minecraft;
import net.vowless.mocapwoodwalkers.test.WoodwalkersTest;

//? if >=1.21.4 {
/** Minimal replacement for the client game test API, which doesn't exist on NeoForge. */
public class HarnessRunner implements ClientModInitializer
//?} elif <1.21.4 {
/*/^* Minimal replacement for the client game test API, which doesn't exist for this version of the game. ^/
public class HarnessRunner implements ClientModInitializer
*///?}
{
	private static boolean started = false;

	@Override public void onInitializeClient()
	{
		//? if >=1.21.4 {
		if (System.getenv("MOCAP_TEST") == null) { return; }
		//?} elif <1.21.4 {
		/*if (System.getProperty("fabric.client.gametest") == null && System.getenv("MOCAP_TEST") == null) { return; }
		*///?}

		ServerTickEvents.END_SERVER_TICK.register(WoodwalkersTest::watch);
		ClientTickEvents.END_CLIENT_TICK.register((minecraft) ->
		{
			ClientGameTestContext.onClientTick();
			//? if >=26.2 {
			if (started || minecraft.gui.screen() == null || minecraft.gui.overlay() != null) { return; }
			//?} elif <26.2 {
			/*if (started || minecraft.screen == null || minecraft.getOverlay() != null) { return; }
			*///?}

			started = true;
			Thread thread = new Thread(HarnessRunner::runTests, "Test thread");
			thread.setDaemon(true);
			thread.start();
		});
	}

	private static void runTests()
	{
		int exitCode = 0;
		//? if >=1.21.4 {
		try { new WoodwalkersTest().runTest(new ClientGameTestContext()); }
		catch (Throwable e)
		//?} elif <1.21.4 {
		/*for (FabricClientGameTest test : FabricLoader.getInstance().getEntrypoints("fabric-client-gametest", FabricClientGameTest.class))
		*///?}
		{
			//? if >=1.21.4 {
			e.printStackTrace();
			exitCode = 1;
			//?} elif <1.21.4 {
			/*try { test.runTest(new ClientGameTestContext()); }
			catch (Throwable e)
			{
				e.printStackTrace();
				exitCode = 1;
				break;
			}
			*///?}
		}
		System.out.println("Tests finished with exit code " + exitCode);
		System.out.flush();
		if (exitCode != 0) { Runtime.getRuntime().halt(exitCode); }
		Minecraft.getInstance().execute(() -> Minecraft.getInstance().stop());
	}
}
