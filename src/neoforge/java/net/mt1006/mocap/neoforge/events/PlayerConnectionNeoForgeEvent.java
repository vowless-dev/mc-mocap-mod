package net.mt1006.mocap.neoforge.events;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.events.PlayerConnectionEvent;
import net.mt1006.mocap.neoforge.PacketHandler;
import net.neoforged.bus.api.SubscribeEvent;
//? if >=1.20.6 {
import net.neoforged.fml.common.EventBusSubscriber;
//?} elif <1.20.6 {
/*import net.neoforged.fml.common.Mod;
*///?}
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

//? if >=1.20.6 {
@EventBusSubscriber(modid = MocapMod.MOD_ID)
//?} elif <1.20.6 {
/*@Mod.EventBusSubscriber(modid = MocapMod.MOD_ID)
*///?}
public class PlayerConnectionNeoForgeEvent
{
	@SubscribeEvent
	public static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event)
	{
		Player player = event.getEntity();
		if (!(player instanceof ServerPlayer)) { return; }

		PlayerConnectionEvent.onPlayerJoin(new PacketHandler.Client((ServerPlayer)player));
	}

	@SubscribeEvent
	public static void onPlayerLeave(PlayerEvent.PlayerLoggedOutEvent event)
	{
		Player player = event.getEntity();
		if (!(player instanceof ServerPlayer)) { return; }

		PlayerConnectionEvent.onPlayerLeave((ServerPlayer)player);
	}
}
