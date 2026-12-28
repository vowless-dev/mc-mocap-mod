package net.vowless.mocapaccessories.test;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.RegisterEvent;

@Mod.EventBusSubscriber(modid = "mocap_accessories", value = Dist.CLIENT)
public class TestEvents
{
	@SubscribeEvent public static void onClientTick(TickEvent.ClientTickEvent event)
	{
		if (event.phase == TickEvent.Phase.END) { SlotTest.clientTick(); }
	}

	@SubscribeEvent(priority = EventPriority.LOWEST) public static void onServerTick(TickEvent.ServerTickEvent event)
	{
		if (event.phase == TickEvent.Phase.END) { SlotTest.serverTick(event.getServer()); }
	}

	@Mod.EventBusSubscriber(modid = "mocap_accessories", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class Setup
	{
		@SubscribeEvent public static void register(RegisterEvent event)
		{
			event.register(Registries.ITEM, new ResourceLocation("mocap_accessories:crown"), () -> TestSlots.create(true));
			event.register(Registries.ITEM, new ResourceLocation("mocap_accessories:pack"), () -> TestSlots.create(false));
		}

		@SubscribeEvent public static void setup(FMLClientSetupEvent event)
		{
			TestSlots.registerRenderers();
		}
	}
}
