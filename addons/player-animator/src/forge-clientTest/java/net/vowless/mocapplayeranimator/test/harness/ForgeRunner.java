package net.vowless.mocapplayeranimator.test.harness;

import net.minecraft.client.Minecraft;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.TickEvent;
import net.vowless.mocapplayeranimator.MocapPlayerAnimator;
import net.vowless.mocapplayeranimator.test.PlayerAnimatorTest;

/** Runs the same test as on Fabric. */
@Mod.EventBusSubscriber(modid = MocapPlayerAnimator.MOD_ID)
public class ForgeRunner
{
	private static boolean started = false;

	@SubscribeEvent public static void onClientTick(TickEvent.ClientTickEvent event)
	{
		if (event.phase != TickEvent.Phase.END) { return; }
		ClientGameTestContext.onClientTick();
		Minecraft minecraft = Minecraft.getInstance();
		if (started || minecraft.screen == null || minecraft.getOverlay() != null) { return; }

		started = true;
		Thread thread = new Thread(ForgeRunner::runTest, "Test thread");
		thread.setDaemon(true);
		thread.start();
	}

	private static void runTest()
	{
		int exitCode = 0;
		try { new PlayerAnimatorTest().runTest(new ClientGameTestContext()); }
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

