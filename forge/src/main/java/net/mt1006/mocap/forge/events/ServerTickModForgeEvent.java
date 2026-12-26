package net.mt1006.mocap.forge.events;

import net.mt1006.mocap.MocapMod;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.TickEvent;

@Mod.EventBusSubscriber(modid = MocapMod.MOD_ID)
public class ServerTickModForgeEvent
{
	@SubscribeEvent
	public static void onServerTick(TickEvent.ServerTickEvent.Post event)
	{
		net.mt1006.mocap.events.ServerTickEvent.onEndTick();
	}
}
