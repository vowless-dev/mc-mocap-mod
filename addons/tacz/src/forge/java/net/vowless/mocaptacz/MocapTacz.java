package net.vowless.mocaptacz;

import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import com.tacz.guns.api.event.common.GunDrawEvent;
import com.tacz.guns.api.event.common.GunFireEvent;
import com.tacz.guns.api.event.common.GunMeleeEvent;
import com.tacz.guns.api.event.common.GunReloadEvent;
import com.tacz.guns.entity.EntityKineticBullet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.mt1006.mocap.api.v1.MocapAPI;
import net.mt1006.mocap.api.v1.extension.MocapExtension;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.TickEvent;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Records what players do with guns of TaCZ and plays it for actors. */
@Mod(MocapTacz.MOD_ID)
public class MocapTacz
{
	public static final String MOD_ID = "mocap_tacz";
	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	private static @Nullable MocapExtension extension = null;

	public MocapTacz()
	{
		if (!net.minecraftforge.fml.ModList.get().isLoaded("tacz")) { return; }
		MocapAPI.executeAfterInit(() ->
		{
			extension = MocapAPI.registerExtension(MOD_ID, (short)1);
			if (extension == null) { LOGGER.error("Failed to register mocap extension!"); return; }
			GunPlayback.bulletsHurt = extension.createSettings("tacz", "TaCZ")
					.addBoolean("bullets_hurt", true, "Bullets of actors hurt mobs and players");
			extension.registerAction(0, (reader, data) -> new GunAction(reader));
			extension.registerStateAction(1, (reader, data) -> new GunState(reader), GunState::fromEntity);
		});

		// after other mods, as they can cancel these events
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, MocapTacz::onDraw);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, MocapTacz::onFire);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, MocapTacz::onReload);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, MocapTacz::onMelee);
		MinecraftForge.EVENT_BUS.addListener(MocapTacz::onHurt);
		MinecraftForge.EVENT_BUS.addListener(MocapTacz::onEntityJoin);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, MocapTacz::onTick); // after mocap
		MinecraftForge.EVENT_BUS.addListener(MocapTacz::onServerStopped);
	}

	private static void onDraw(GunDrawEvent event)
	{
		record(event.getEntity(), event.getLogicalSide(), GunAction.Type.DRAW, 0.0f);
	}

	/** Bursts call it for every bullet, so each of them is recorded in the right tick. */
	private static void onFire(GunFireEvent event)
	{
		if (event.isCanceled()) { return; }
		record(event.getShooter(), event.getLogicalSide(), GunAction.Type.SHOOT, IGunOperator.fromLivingEntity(event.getShooter()).getDataHolder().chargeProgress);
	}

	private static void onReload(GunReloadEvent event)
	{
		if (!event.isCanceled()) { record(event.getEntity(), event.getLogicalSide(), GunAction.Type.RELOAD, 0.0f); }
	}

	private static void onMelee(GunMeleeEvent event)
	{
		if (!event.isCanceled()) { record(event.getShooter(), event.getLogicalSide(), GunAction.Type.MELEE, 0.0f); }
	}

	private static void record(LivingEntity entity, LogicalSide side, GunAction.Type type, float charge)
	{
		if (extension == null || side != LogicalSide.SERVER || !extension.isRecordingActive() || !(entity instanceof Player player)) { return; }
		extension.findRecordingByRecordedPlayer(player)
				.forEach((recording) -> recording.addAction(new GunAction(type, player.getXRot(), player.getYRot(), charge)));
	}

	private static void onHurt(EntityHurtByGunEvent.Pre event)
	{
		if (event.getLogicalSide() == LogicalSide.SERVER && !GunPlayback.canHurt(event.getAttacker())) { event.setCanceled(true); }
	}

	/** Mocap also records bullets as entities, but actors fire real ones. */
	private static void onEntityJoin(EntityJoinLevelEvent event)
	{
		if (!event.getLevel().isClientSide() && event.getEntity() instanceof EntityKineticBullet bullet
				&& bullet.getTags().contains("mocap_entity") && GunPlayback.isActor(bullet.getOwner())) { event.setCanceled(true); }
	}

	private static void onTick(TickEvent.ServerTickEvent event)
	{
		if (event.phase == TickEvent.Phase.END) { GunPlayback.onEndTick(); }
	}

	private static void onServerStopped(ServerStoppedEvent event)
	{
		GunPlayback.onServerStop();
	}
}
