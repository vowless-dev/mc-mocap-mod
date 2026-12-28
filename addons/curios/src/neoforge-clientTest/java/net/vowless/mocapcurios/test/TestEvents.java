package net.vowless.mocapcurios.test;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
//? if (>=1.20.6 && <1.21.4) || >=26.1 {
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
//?} elif <1.20.6 {
/*import net.neoforged.neoforge.event.TickEvent;
import net.neoforged.fml.common.Mod;
*///?} elif >=1.21.4 && <26.1 {
/*import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import top.theillusivec4.curios.common.data.CuriosSlotResources;
*///?}

//? if >=1.20.6 {
@EventBusSubscriber(modid = "mocap_curios", value = Dist.CLIENT)
//?} elif <1.20.6 {
/*@Mod.EventBusSubscriber(modid = "mocap_curios", value = Dist.CLIENT)
*///?}
public class TestEvents
{
	//? if >=1.20.6 {
	@SubscribeEvent public static void onClientTick(ClientTickEvent.Post event)
	//?} elif <1.20.6 {
	/*@SubscribeEvent public static void onClientTick(TickEvent.ClientTickEvent event)
	*///?}
	{
		//? if >=1.20.6 {
		SlotTest.clientTick();
		//?} elif <1.20.6 {
		/*if (event.phase == TickEvent.Phase.END) { SlotTest.clientTick(); }
		*///?}
	}

	//? if >=1.20.6 {
	@SubscribeEvent(priority = EventPriority.LOWEST) public static void onServerTick(ServerTickEvent.Post event)
	//?} elif <1.20.6 {
	/*@SubscribeEvent(priority = EventPriority.LOWEST) public static void onServerTick(TickEvent.ServerTickEvent event)
	*///?}
	{
		//? if >=1.20.6 {
		SlotTest.serverTick(event.getServer());
		//?} elif <1.20.6 {
		/*if (event.phase == TickEvent.Phase.END) { SlotTest.serverTick(event.getServer()); }
		*///?}
	}
//? if >=1.21.4 && <26.1 {
/*
	/^* This version of Curios forgets all slots after "/reload" and loads them only when the server starts. ^/
	@SubscribeEvent(priority = EventPriority.HIGHEST) public static void onReload(OnDatapackSyncEvent event)
	{
		if (event.getPlayer() == null) { CuriosSlotResources.SERVER.populateData(); }
	}
*///?}
}
