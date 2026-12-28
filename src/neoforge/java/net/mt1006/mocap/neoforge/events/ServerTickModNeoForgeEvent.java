package net.mt1006.mocap.neoforge.events;

import net.mt1006.mocap.MocapMod;
import net.neoforged.bus.api.SubscribeEvent;
//? if >=1.20.6 {
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
//?} elif <1.20.6 {
/*import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.TickEvent;
*///?}

//? if >=1.20.6 {
@EventBusSubscriber(modid = MocapMod.MOD_ID)
//?} elif <1.20.6 {
/*@Mod.EventBusSubscriber(modid = MocapMod.MOD_ID)
*///?}
public class ServerTickModNeoForgeEvent
{
	@SubscribeEvent
	//? if >=1.20.6 {
	public static void onServerTick(ServerTickEvent.Post event)
	//?} elif <1.20.6 {
	/*public static void onServerTick(TickEvent.ServerTickEvent event)
	*///?}
	{
		//? if >=1.20.6 {
		net.mt1006.mocap.events.ServerTickEvent.onEndTick();
		//?} elif <1.20.6 {
		/*if (event.phase == TickEvent.Phase.END) { net.mt1006.mocap.events.ServerTickEvent.onEndTick(); }
		*///?}
	}
}
