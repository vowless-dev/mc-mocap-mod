package net.mt1006.mocap.neoforge.events;

import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.events.ChatEvent;
import net.neoforged.bus.api.SubscribeEvent;
//? if >=1.20.6 {
import net.neoforged.fml.common.EventBusSubscriber;
//?} elif <1.20.6 {
/*import net.neoforged.fml.common.Mod;
*///?}
import net.neoforged.neoforge.event.ServerChatEvent;

//? if >=1.20.6 {
@EventBusSubscriber(modid = MocapMod.MOD_ID)
//?} elif <1.20.6 {
/*@Mod.EventBusSubscriber(modid = MocapMod.MOD_ID)
*///?}
public class ChatNeoForgeEvent
{
	@SubscribeEvent
	public static void onChatMessage(ServerChatEvent event)
	{
		ChatEvent.onChatMessage(event.getMessage(), event.getPlayer());
	}
}
