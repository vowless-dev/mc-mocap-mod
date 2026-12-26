package net.mt1006.mocap.forge.events;

import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.events.ChatEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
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
