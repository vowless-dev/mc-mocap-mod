package net.vowless.mocapcurios.test;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "mocap_curios", value = Dist.CLIENT)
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
}
