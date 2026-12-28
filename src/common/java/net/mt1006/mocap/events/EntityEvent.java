package net.mt1006.mocap.events;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.mt1006.mocap.mocap.actions.EntityUpdate;
import net.mt1006.mocap.mocap.actions.Hurt;
import net.minecraft.world.entity.Entity;
import net.mt1006.mocap.mocap.recording.RecordingContext;
import net.mt1006.mocap.mocap.recording.EntityTracker;
import net.mt1006.mocap.mocap.actions.PickUpItem;
import net.mt1006.mocap.mocap.playing.PlaybackManager;
import net.mt1006.mocap.mocap.recording.RecordingManager;

public class EntityEvent
{
	public static void onEntityHurt(LivingEntity entity)
	{
		if (RecordingManager.isActive() && entity.level() instanceof ServerLevel)
		{
			RecordingManager.byRecordedPlayer(entity).forEach((ctx) -> ctx.addAction(Hurt.INSTANCE));
			RecordingManager.listTrackedEntities(entity).forEach((e) -> e.getParent().addAction(EntityUpdate.hurt(e.getId())));
		}
	}

	public static void onItemPickup(LivingEntity entity, Entity item, int count)
	{
		if (!(entity.level() instanceof ServerLevel)) { return; }
		for (RecordingContext ctx : RecordingManager.byRecordedPlayer(entity))
		{
			EntityTracker.TrackedEntity trackedEntity = ctx.getTrackedEntity(item);
			if (trackedEntity != null) { ctx.addAction(new PickUpItem(trackedEntity.getId(), count)); }
		}
	}

	public static boolean onEntityDrop(LivingEntity entity)
	{
		//? if >=26.1 {
		return !PlaybackManager.playbacks.isEmpty() && entity.entityTags().contains(PlaybackManager.MOCAP_ENTITY_TAG);
		//?} elif <26.1 {
		/*return !PlaybackManager.playbacks.isEmpty() && entity.getTags().contains(PlaybackManager.MOCAP_ENTITY_TAG);
		*///?}
	}

	public static void onPlayerRespawn(ServerPlayer oldPlayer, ServerPlayer newPlayer)
	{
		if (!RecordingManager.isActive() && !RecordingManager.waitingForRespawn.isEmpty()) { RecordingManager.waitingForRespawn.clear(); }
		if (RecordingManager.waitingForRespawn.isEmpty()) { return; }

		RecordingManager.waitingForRespawn.byKey.get(oldPlayer).forEach((ctx) -> ctx.onRespawn(newPlayer));
		RecordingManager.waitingForRespawn.byKey.removeAll(oldPlayer);
	}

	public static void onPlayerDeath(ServerPlayer player, Component deathMessage)
	{
		if (RecordingManager.isActive()) {
			RecordingManager.byRecordedPlayer(player).forEach((ctx) -> ctx.recordDeath(deathMessage));
		}
	}
}
