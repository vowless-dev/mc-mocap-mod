package net.mt1006.mocap.mocap.playing;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.mt1006.mocap.mixin.fields.ChunkMapFields;

import java.util.*;

/** Real entities which are invisible for players, because their recorded versions are currently played. */
public class HiddenEntities
{
	private static final Map<Entity, Set<Object>> hiddenBy = new IdentityHashMap<>();

	/** Entity stays hidden until every owner (playback) shows it again. */
	public static void hide(Entity entity, Object owner)
	{
		boolean wasVisible = !isHidden(entity);
		hiddenBy.computeIfAbsent(entity, (e) -> Collections.newSetFromMap(new IdentityHashMap<>())).add(owner);
		if (wasVisible) { refresh(entity); }
	}

	public static void showAll(Object owner)
	{
		List<Entity> toShow = new ArrayList<>();
		hiddenBy.forEach((entity, owners) ->
		{
			if (owners.remove(owner) && owners.isEmpty()) { toShow.add(entity); }
		});
		toShow.forEach(hiddenBy::remove);
		toShow.forEach(HiddenEntities::refresh);
	}

	public static boolean isHidden(Entity entity)
	{
		return !hiddenBy.isEmpty() && hiddenBy.containsKey(entity);
	}

	private static void refresh(Entity entity)
	{
		if (entity.isRemoved() || !(entity.level() instanceof ServerLevel level)) { return; }
		Object trackedEntity = ((ChunkMapFields)level.getChunkSource().chunkMap).getEntityMap().get(entity.getId());
		if (trackedEntity instanceof Refreshable refreshable) { refreshable.mocap$refresh(level); }
	}

	/** Clients move entities smoothly to the new position, so after a teleportation it would be visible between both places. */
	public static void respawnAfterTeleport(Entity entity)
	{
		if (entity.isRemoved() || !(entity.level() instanceof ServerLevel level)) { return; }
		Object trackedEntity = ((ChunkMapFields)level.getChunkSource().chunkMap).getEntityMap().get(entity.getId());
		if (trackedEntity instanceof Refreshable refreshable) { refreshable.mocap$respawn(level); }
	}

	public interface Refreshable
	{
		void mocap$refresh(ServerLevel level);
		void mocap$respawn(ServerLevel level);
	}
}
