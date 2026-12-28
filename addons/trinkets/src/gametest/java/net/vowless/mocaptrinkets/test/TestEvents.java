package net.vowless.mocaptrinkets.test;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//? if >=1.21.4 {
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
//?}
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
//? if >=26.1 {
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
//?}

//? if >=1.21.4 {
public class TestEvents implements ClientModInitializer, FabricClientGameTest
//?} elif <1.21.4 {
/*public class TestEvents implements ClientModInitializer
*///?}
{
	//? if >=1.21.4 {
	/** Fabric would close the game right after starting it. The test closes it when it's finished. */
	@Override public void runTest(ClientGameTestContext context)
	{
		context.waitFor((minecraft) -> false, ClientGameTestContext.NO_TIMEOUT);
	}

	//?}
	@Override public void onInitializeClient()
	{
		//? if >=26.1 {
		TestSlots.registerAttribute();
		register("crown", true);
		register("pack", false);
		TestSlots.setup();
		//?} elif <26.1 {
		/*TestSlots.register();
		*///?}
		ClientTickEvents.END_CLIENT_TICK.register((minecraft) -> SlotTest.clientTick());
		ServerTickEvents.END_SERVER_TICK.register(SlotTest::serverTick);
	}
//? if >=26.1 {

	private static void register(String name, boolean crown)
	{
		Identifier id = Identifier.fromNamespaceAndPath("mocap_trinkets_test", name);
		Registry.register(BuiltInRegistries.ITEM, id, TestSlots.create(crown, id));
	}
//?}
}
