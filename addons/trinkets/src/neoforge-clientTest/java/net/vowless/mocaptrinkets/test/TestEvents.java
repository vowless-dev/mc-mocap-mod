package net.vowless.mocaptrinkets.test;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = "mocap_trinkets", value = Dist.CLIENT)
public class TestEvents
{
	@SubscribeEvent public static void onClientTick(ClientTickEvent.Post event)
	{
		SlotTest.clientTick();
	}

	@SubscribeEvent(priority = EventPriority.LOWEST) public static void onServerTick(ServerTickEvent.Post event)
	{
		SlotTest.serverTick(event.getServer());
	}

	@EventBusSubscriber(modid = "mocap_trinkets", value = Dist.CLIENT)
	public static class Setup
	{
		@SubscribeEvent public static void register(RegisterEvent event)
		{
			if (event.getRegistryKey().equals(Registries.ATTRIBUTE)) { TestSlots.registerAttribute(); }
			register(event, "crown", true);
			register(event, "pack", false);
		}

		private static void register(RegisterEvent event, String name, boolean crown)
		{
			Identifier id = Identifier.fromNamespaceAndPath("mocap_trinkets", name);
			event.register(Registries.ITEM, id, () -> TestSlots.create(crown, id));
		}

		@SubscribeEvent public static void setup(FMLClientSetupEvent event)
		{
			TestSlots.setup();
		}
	}
}
