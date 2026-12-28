package net.vowless.mocapparcool;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.mt1006.mocap.api.v1.MocapAPI;
import net.mt1006.mocap.api.v1.extension.MocapExtension;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.TickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Records moves of ParCool and plays them for actors. */
@Mod(MocapParCool.MOD_ID)
public class MocapParCool
{
	public static final String MOD_ID = "mocap_parcool";
	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public MocapParCool()
	{
		if (!net.minecraftforge.fml.ModList.get().isLoaded("parcool")) { return; }
		MocapAPI.executeAfterInit(() ->
		{
			MocapExtension extension = MocapAPI.registerExtension(MOD_ID, (short)1);
			if (extension == null) { LOGGER.error("Failed to register mocap extension!"); return; }
			extension.registerStateAction(0, (reader, data) -> new MoveState(reader), MoveState::fromEntity);
		});

		MinecraftForge.EVENT_BUS.addListener(MocapParCool::onStartTracking);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, (TickEvent.ServerTickEvent event) -> // after mocap
		{
			if (event.phase == TickEvent.Phase.END) { MovePlayback.onEndTick(); }
		});
		MinecraftForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> MovePlayback.onServerStop());
	}

	private static void onStartTracking(PlayerEvent.StartTracking event)
	{
		if (event.getTarget() instanceof Player actor && event.getEntity() instanceof ServerPlayer viewer) { MovePlayback.onStartTracking(actor, viewer); }
	}
}
