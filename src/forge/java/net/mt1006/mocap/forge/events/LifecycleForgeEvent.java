//? if >=1.20.2 {
package net.mt1006.mocap.forge.events;

import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.events.LifecycleEvent;
//? if >=1.21.8 {
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
//?} elif >=1.20.2 && <1.21.8 {
/*import net.minecraftforge.eventbus.api.SubscribeEvent;
*///?}
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;

@Mod.EventBusSubscriber(modid = MocapMod.MOD_ID)
public class LifecycleForgeEvent
{
	@SubscribeEvent
	public static void onServerStart(ServerStartedEvent event)
	{
		LifecycleEvent.onServerStart(event.getServer());
	}

	@SubscribeEvent
	public static void onServerStop(ServerStoppingEvent event)
	{
		LifecycleEvent.onServerStop(event.getServer());
	}
}

//?}