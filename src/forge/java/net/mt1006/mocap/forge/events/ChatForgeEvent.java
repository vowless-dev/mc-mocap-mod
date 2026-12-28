//? if >=1.20.2 {
package net.mt1006.mocap.forge.events;

import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.events.ChatEvent;
//? if >=1.21.8 {
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
//?} elif >=1.20.2 && <1.21.8 {
/*import net.minecraftforge.eventbus.api.SubscribeEvent;
*///?}
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.ServerChatEvent;

@Mod.EventBusSubscriber(modid = MocapMod.MOD_ID)
public class ChatForgeEvent
{
	@SubscribeEvent
	public static void onChatMessage(ServerChatEvent event)
	{
		ChatEvent.onChatMessage(event.getMessage(), event.getPlayer());
	}
}

//?}