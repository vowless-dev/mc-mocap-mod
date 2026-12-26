package net.mt1006.mocap.forge.events;

import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.events.EntityEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.living.LivingDropsEvent;

@Mod.EventBusSubscriber(modid = MocapMod.MOD_ID)
public class EntityForgeEvent
{
	@SubscribeEvent
	public static boolean onEntityDrop(LivingDropsEvent event)
	{
		return EntityEvent.onEntityDrop(event.getEntity()); // true cancels it
	}

	@SubscribeEvent
	public static void onLivingDeath(net.minecraftforge.event.entity.living.LivingDeathEvent event)
	{
		if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player)
		{
			EntityEvent.onPlayerDeath(player, player.getCombatTracker().getDeathMessage());
		}
	}
}
