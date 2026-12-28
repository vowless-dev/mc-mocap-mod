package net.mt1006.mocap.neoforge.events;

import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.events.EntityEvent;
import net.neoforged.bus.api.SubscribeEvent;
//? if >=1.21.1 {
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
//?} elif <1.20.6 {
/*import net.neoforged.fml.common.Mod;
*///?} elif =1.20.6 {
/*import net.neoforged.fml.common.EventBusSubscriber;
*///?}
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

//? if >=1.20.6 {
@EventBusSubscriber(modid = MocapMod.MOD_ID)
//?} elif <1.20.6 {
/*@Mod.EventBusSubscriber(modid = MocapMod.MOD_ID)
*///?}
public class EntityNeoForgeEvent
{
	//? if >=26.2 {
	@SubscribeEvent
	public static void onEntityHurt(LivingDamageEvent.Post event)
	{
		if (event.getInflictedDamage() != 0.0f || event.getBlockedDamage() == 0.0f)
		{
			EntityEvent.onEntityHurt(event.getEntity());
		}
	}

	//?} elif >=1.21.1 && <26.1 {
	/*@SubscribeEvent
	public static void onEntityHurt(LivingDamageEvent.Post event)
	{
		if (event.getNewDamage() != 0.0f || event.getBlockedDamage() == 0.0f)
		{
			EntityEvent.onEntityHurt(event.getEntity());
		}
	}

	*///?} elif =26.1 {
	/*@SubscribeEvent
	public static void onEntityHurt(LivingDamageEvent.Post event)
	{
		if (event.getHealthDamage() != 0.0f || event.getBlockedDamage() == 0.0f)
		{
			EntityEvent.onEntityHurt(event.getEntity());
		}
	}

	*///?}
	@SubscribeEvent
	public static void onEntityDrop(LivingDropsEvent event)
	{
		if (EntityEvent.onEntityDrop(event.getEntity())) { event.setCanceled(true); }
	}

	@SubscribeEvent
	public static void onLivingDeath(net.neoforged.neoforge.event.entity.living.LivingDeathEvent event)
	{
		if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player)
		{
			EntityEvent.onPlayerDeath(player, player.getCombatTracker().getDeathMessage());
		}
	}
}
