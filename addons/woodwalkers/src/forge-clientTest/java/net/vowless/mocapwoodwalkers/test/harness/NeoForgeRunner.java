//? if <1.20.2 {
/*package net.vowless.mocapwoodwalkers.test.harness;

import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.vowless.mocapwoodwalkers.MocapWoodwalkers;
import net.vowless.mocapwoodwalkers.test.WoodwalkersTest;

/^* Runs the same test as on Fabric. ^/
@EventBusSubscriber(modid = MocapWoodwalkers.MOD_ID)
public class NeoForgeRunner
{
	private static boolean started = false;

	@SubscribeEvent public static void onServerTick(ServerTickEvent.Post event)
	{
		WoodwalkersTest.watch(event.getServer());
	}

	@SubscribeEvent public static void onClientTick(ClientTickEvent.Post event)
	{
		ClientGameTestContext.onClientTick();
		Minecraft minecraft = Minecraft.getInstance();
		if (started || minecraft.screen == null || minecraft.getOverlay() != null) { return; }

		started = true;
		Thread thread = new Thread(NeoForgeRunner::runTest, "Test thread");
		thread.setDaemon(true);
		thread.start();
	}

	private static void runTest()
	{
		int exitCode = 0;
		try { new WoodwalkersTest().runTest(new ClientGameTestContext()); }
		catch (Throwable e)
		{
			e.printStackTrace();
			exitCode = 1;
		}
		System.out.println("Tests finished with exit code " + exitCode);
		System.out.flush();
		Runtime.getRuntime().halt(exitCode);
	}
}

*///?}