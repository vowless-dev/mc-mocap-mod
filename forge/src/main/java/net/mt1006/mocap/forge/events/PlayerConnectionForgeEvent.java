package net.mt1006.mocap.forge.events;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.events.PlayerConnectionEvent;
import net.mt1006.mocap.forge.PacketHandler;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.player.PlayerEvent;

@Mod.EventBusSubscriber(modid = MocapMod.MOD_ID)
public class PlayerConnectionForgeEvent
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
