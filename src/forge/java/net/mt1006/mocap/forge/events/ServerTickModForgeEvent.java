//? if >=1.20.2 {
package net.mt1006.mocap.forge.events;

import net.mt1006.mocap.MocapMod;
//? if >=1.21.8 {
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
//?} elif >=1.20.2 && <1.21.8 {
/*import net.minecraftforge.eventbus.api.SubscribeEvent;
*///?}
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.TickEvent;

@Mod.EventBusSubscriber(modid = MocapMod.MOD_ID)
public class ServerTickModForgeEvent
{
	@SubscribeEvent
	//? if >=1.21.8 {
	public static void onServerTick(TickEvent.ServerTickEvent.Post event)
	//?} elif >=1.20.2 && <1.21.8 {
	/*public static void onServerTick(TickEvent.ServerTickEvent event)
	*///?}
	{
		//? if >=1.21.8 {
		net.mt1006.mocap.events.ServerTickEvent.onEndTick();
		//?} elif >=1.20.2 && <1.21.8 {
		/*if (event.phase == TickEvent.Phase.END) { net.mt1006.mocap.events.ServerTickEvent.onEndTick(); }
		*///?}
	}
}

//?}