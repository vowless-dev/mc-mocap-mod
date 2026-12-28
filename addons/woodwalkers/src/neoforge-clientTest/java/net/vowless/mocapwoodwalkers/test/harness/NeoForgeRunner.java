package net.vowless.mocapwoodwalkers.test.harness;

//? if >=1.21.8 {
import net.minecraft.SharedConstants;
//?}
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.SubscribeEvent;
//? if >=1.20.6 {
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
//?} elif <1.20.6 {
/*import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.TickEvent;
*///?}
import net.vowless.mocapwoodwalkers.MocapWoodwalkers;
import net.vowless.mocapwoodwalkers.test.WoodwalkersTest;

/** Runs the same test as on Fabric. */
//? if >=1.20.6 {
@EventBusSubscriber(modid = MocapWoodwalkers.MOD_ID)
//?} elif <1.20.6 {
/*@Mod.EventBusSubscriber(modid = MocapWoodwalkers.MOD_ID)
*///?}
public class NeoForgeRunner
{
	private static boolean started = false;

	//? if >=1.21.8 {
	static
	{
		// NeoForge refuses synced data that Woodwalkers adds to wolves, but only in development. Real games just show a warning
		SharedConstants.IS_RUNNING_IN_IDE = false;
	}

	@SubscribeEvent public static void onServerTick(ServerTickEvent.Post event)
	{
	//?} elif <1.20.6 {
	/*@SubscribeEvent public static void onServerTick(TickEvent.ServerTickEvent event)
	{
		if (event.phase != TickEvent.Phase.END) { return; }
	*///?} elif >=1.20.6 && <1.21.8 {
	/*@SubscribeEvent public static void onServerTick(ServerTickEvent.Post event)
	{
	*///?}
		WoodwalkersTest.watch(event.getServer());
	}

	//? if >=1.20.6 {
	@SubscribeEvent public static void onClientTick(ClientTickEvent.Post event)
	//?} elif <1.20.6 {
	/*@SubscribeEvent public static void onClientTick(TickEvent.ClientTickEvent event)
	*///?}
	{
		//? if <1.20.6 {
		/*if (event.phase != TickEvent.Phase.END) { return; }
		*///?}
		ClientGameTestContext.onClientTick();
		Minecraft minecraft = Minecraft.getInstance();
		//? if >=26.2 {
		if (started || minecraft.gui.screen() == null || minecraft.gui.overlay() != null) { return; }
		//?} elif <26.2 {
		/*if (started || minecraft.screen == null || minecraft.getOverlay() != null) { return; }
		*///?}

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
