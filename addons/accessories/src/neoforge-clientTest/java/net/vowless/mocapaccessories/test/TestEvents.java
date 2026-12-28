package net.vowless.mocapaccessories.test;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
//? if <1.21.1 {
/*import net.neoforged.neoforge.event.TickEvent;
*///?}
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
//? if >=1.21.1 {
import net.neoforged.fml.common.EventBusSubscriber;
//?} elif <1.21.1 {
/*import net.neoforged.fml.common.Mod;
*///?}
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
//? if >=1.21.1 {
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
//?}
import net.neoforged.neoforge.registries.RegisterEvent;

//? if >=1.21.1 {
@EventBusSubscriber(modid = "mocap_accessories", value = Dist.CLIENT)
//?} elif <1.21.1 {
/*@Mod.EventBusSubscriber(modid = "mocap_accessories", value = Dist.CLIENT)
*///?}
public class TestEvents
{
	//? if >=1.21.1 {
	@SubscribeEvent public static void onClientTick(ClientTickEvent.Post event)
	//?} elif <1.21.1 {
	/*@SubscribeEvent public static void onClientTick(TickEvent.ClientTickEvent event)
	*///?}
	{
		//? if >=1.21.1 {
		SlotTest.clientTick();
		//?} elif <1.21.1 {
		/*if (event.phase == TickEvent.Phase.END) { SlotTest.clientTick(); }
		*///?}
	}

	//? if >=1.21.1 {
	@SubscribeEvent(priority = EventPriority.LOWEST) public static void onServerTick(ServerTickEvent.Post event)
	//?} elif <1.21.1 {
	/*@SubscribeEvent(priority = EventPriority.LOWEST) public static void onServerTick(TickEvent.ServerTickEvent event)
	*///?}
	{
		//? if >=1.21.1 {
		SlotTest.serverTick(event.getServer());
		//?} elif <1.21.1 {
		/*if (event.phase == TickEvent.Phase.END) { SlotTest.serverTick(event.getServer()); }
		*///?}
	}

	//? if >=1.21.8 {
	@EventBusSubscriber(modid = "mocap_accessories", value = Dist.CLIENT)
	//?} elif <1.21.1 {
	/*@Mod.EventBusSubscriber(modid = "mocap_accessories", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	*///?} elif >=1.21.1 && <1.21.8 {
	/*@EventBusSubscriber(modid = "mocap_accessories", bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	*///?}
	public static class Setup
	{
		@SubscribeEvent public static void register(RegisterEvent event)
		{
			//? if >=1.21.3 {
			register(event, "crown", true);
			register(event, "pack", false);
		}

		private static void register(RegisterEvent event, String name, boolean crown)
		{
			ResourceLocation id = ResourceLocation.fromNamespaceAndPath("mocap_accessories", name);
			event.register(Registries.ITEM, id, () -> TestSlots.create(crown, id));
			//?} elif <1.21.1 {
			/*event.register(Registries.ITEM, new ResourceLocation("mocap_accessories:crown"), () -> TestSlots.create(true));
			event.register(Registries.ITEM, new ResourceLocation("mocap_accessories:pack"), () -> TestSlots.create(false));
			*///?} elif =1.21.1 {
			/*event.register(Registries.ITEM, ResourceLocation.parse("mocap_accessories:crown"), () -> TestSlots.create(true));
			event.register(Registries.ITEM, ResourceLocation.parse("mocap_accessories:pack"), () -> TestSlots.create(false));
			*///?}
		}

		@SubscribeEvent public static void setup(FMLClientSetupEvent event)
		{
			TestSlots.registerRenderers();
		}
	}
}
