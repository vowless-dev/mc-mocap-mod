package net.vowless.mocapparcool;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.mt1006.mocap.api.v1.MocapAPI;
import net.mt1006.mocap.api.v1.extension.MocapExtension;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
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
		if (!net.neoforged.fml.ModList.get().isLoaded("parcool")) { return; }
		MocapAPI.executeAfterInit(() ->
		{
			MocapExtension extension = MocapAPI.registerExtension(MOD_ID, (short)1);
			if (extension == null) { LOGGER.error("Failed to register mocap extension!"); return; }
			extension.registerStateAction(0, (reader, data) -> new MoveState(reader), MoveState::fromEntity);
		});

		NeoForge.EVENT_BUS.addListener(MocapParCool::onStartTracking);
		NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ServerTickEvent.Post.class, (event) -> MovePlayback.onEndTick()); // after mocap
		NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, (event) -> MovePlayback.onServerStop());
	}

	private static void onStartTracking(PlayerEvent.StartTracking event)
	{
		if (event.getTarget() instanceof Player actor && event.getEntity() instanceof ServerPlayer viewer) { MovePlayback.onStartTracking(actor, viewer); }
	}
}
