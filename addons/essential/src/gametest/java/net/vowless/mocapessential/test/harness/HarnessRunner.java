//? if <1.21.4 {
/*package net.vowless.mocapessential.test.harness;

import net.minecraft.client.Minecraft;

import java.util.List;
import java.util.function.Supplier;

/^* Minimal replacement for the client game test API, which doesn't exist for this version of the game. Used by both loaders. ^/
public class HarnessRunner
{
	private static boolean started = false;

	public static void onTick(Minecraft minecraft, Supplier<List<FabricClientGameTest>> tests)
	{
		ClientGameTestContext.onClientTick();
		if (started || minecraft.screen == null || minecraft.getOverlay() != null) { return; }

		started = true;
		Thread thread = new Thread(() -> runTests(tests.get()), "Test thread");
		thread.setDaemon(true);
		thread.start();
	}

	private static void runTests(List<FabricClientGameTest> tests)
	{
		int exitCode = 0;
		for (FabricClientGameTest test : tests)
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