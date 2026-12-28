package net.mt1006.mocap.neoforge.events;

import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.events.LifecycleEvent;
import net.neoforged.bus.api.SubscribeEvent;
//? if >=1.21.1 {
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
//?} elif <1.20.6 {
/*import net.neoforged.fml.common.Mod;
*///?} elif =1.20.6 {
/*import net.neoforged.fml.common.EventBusSubscriber;
*///?}
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

//? if >=1.20.6 {
@EventBusSubscriber(modid = MocapMod.MOD_ID)
//?} elif <1.20.6 {
/*@Mod.EventBusSubscriber(modid = MocapMod.MOD_ID)
*///?}
public class LifecycleNeoForgeEvent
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
//? if >=1.21.1 {

	@SubscribeEvent
	public static void onClientDisconnect(ClientPlayerNetworkEvent.LoggingOut event)
	{
		LifecycleEvent.onClientDisconnect();
	}
//?}
}
