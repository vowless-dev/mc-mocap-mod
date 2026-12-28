//? if <1.20.2 {
/*package net.mt1006.mocap.neoforge.events;

import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.events.ChatEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.ServerChatEvent;

@Mod.EventBusSubscriber(modid = MocapMod.MOD_ID)
public class ChatNeoForgeEvent
{
	@SubscribeEvent
	public static void onChatMessage(ServerChatEvent event)
	{
		ChatEvent.onChatMessage(event.getMessage(), event.getPlayer());
	}
}

*///?}