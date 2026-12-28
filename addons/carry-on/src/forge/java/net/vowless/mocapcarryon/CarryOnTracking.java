//? if >=1.21.8 && <26.3 {
/*package net.vowless.mocapcarryon;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.mt1006.mocap.utils.FakePlayer;
import tschipp.carryon.Constants;
import tschipp.carryon.common.carry.CarryOnDataManager;
import tschipp.carryon.networking.ClientboundSyncCarryDataPacket;
import tschipp.carryon.platform.Services;

/^* Carry On for Forge mixes up both players in this version, so someone who starts to see the actor wouldn't see what it carries. ^/
public class CarryOnTracking
{
	public static void register()
	{
		PlayerEvent.StartTracking.BUS.addListener(CarryOnTracking::onStartTracking);
	}

	private static void onStartTracking(PlayerEvent.StartTracking event)
	{
		if (!(event.getTarget() instanceof FakePlayer actor) || !(event.getEntity() instanceof ServerPlayer player)) { return; }
		Services.PLATFORM.sendPacketToPlayer(Constants.PACKET_ID_SYNC_CARRY_ON_DATA,
				new ClientboundSyncCarryDataPacket(actor.getId(), CarryOnDataManager.getCarryData(actor)), player);
	}
}
*///?}
