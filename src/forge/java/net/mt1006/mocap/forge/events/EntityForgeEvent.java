//? if >=1.20.2 {
package net.mt1006.mocap.forge.events;

import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.events.EntityEvent;
//? if >=1.21.8 {
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
//?} elif >=1.20.2 && <1.21.8 {
/*import net.minecraftforge.eventbus.api.SubscribeEvent;
*///?}
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.living.LivingDropsEvent;

@Mod.EventBusSubscriber(modid = MocapMod.MOD_ID)
public class EntityForgeEvent
{
	@SubscribeEvent
	//? if >=1.21.8 {
	public static boolean onEntityDrop(LivingDropsEvent event)
	//?} elif >=1.20.2 && <1.21.8 {
	/*public static void onEntityDrop(LivingDropsEvent event)
	*///?}
	{
		//? if >=1.21.8 {
		return EntityEvent.onEntityDrop(event.getEntity()); // true cancels it
		//?} elif >=1.20.2 && <1.21.8 {
		/*if (EntityEvent.onEntityDrop(event.getEntity())) { event.setCanceled(true); }
		*///?}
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

//?}