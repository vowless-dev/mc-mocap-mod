//? if >=1.20.4 {
package net.vowless.mocapcarryon;

//? if >=1.21.8 && <26.3 {
/*import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
*///?}
import net.minecraftforge.fml.common.Mod;
//? if >=1.21.8 && <26.3 {
/*import net.mt1006.mocap.utils.FakePlayer;
import tschipp.carryon.Constants;
import tschipp.carryon.common.carry.CarryOnDataManager;
import tschipp.carryon.networking.ClientboundSyncCarryDataPacket;
import tschipp.carryon.platform.Services;
*///?}

@Mod(MocapCarryOn.MOD_ID)
public class MocapCarryOnForge
{
	public MocapCarryOnForge()
	{
		if (!net.minecraftforge.fml.ModList.get().isLoaded("carryon")) { return; }
		MocapCarryOn.init();
	//? if >=1.21.8 && <26.3 {
		/*PlayerEvent.StartTracking.BUS.addListener(MocapCarryOnForge::onStartTracking);
	}

	/^* Carry On for Forge mixes up both players in this version, so someone who starts to see the actor wouldn't see what it carries. ^/
	private static void onStartTracking(PlayerEvent.StartTracking event)
	{
		if (!(event.getTarget() instanceof FakePlayer actor) || !(event.getEntity() instanceof ServerPlayer player)) { return; }
		Services.PLATFORM.sendPacketToPlayer(Constants.PACKET_ID_SYNC_CARRY_ON_DATA,
				new ClientboundSyncCarryDataPacket(actor.getId(), CarryOnDataManager.getCarryData(actor)), player);
	*///?}
	}
}

//?}