//? if <1.20.2 {
/*package net.mt1006.mocap.neoforge.events;

import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.events.EntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.living.LivingDropsEvent;

@Mod.EventBusSubscriber(modid = MocapMod.MOD_ID)
public class EntityNeoForgeEvent
{
	@SubscribeEvent
	public static void onEntityDrop(LivingDropsEvent event)
	{
		if (EntityEvent.onEntityDrop(event.getEntity())) { event.setCanceled(true); }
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

*///?}