//? if <1.20.2 {
/*package net.mt1006.mocap.neoforge.events;

import net.mt1006.mocap.MocapMod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.TickEvent;

@Mod.EventBusSubscriber(modid = MocapMod.MOD_ID)
public class ServerTickModNeoForgeEvent
{
	@SubscribeEvent
	public static void onServerTick(TickEvent.ServerTickEvent event)
	{
		if (event.phase == TickEvent.Phase.END) { net.mt1006.mocap.events.ServerTickEvent.onEndTick(); }
	}
}

*///?}