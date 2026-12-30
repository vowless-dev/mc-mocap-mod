//? if >=1.21.11 {
package net.vowless.mocapcreate;

import com.zurrtum.create.content.contraptions.AbstractContraptionEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Which contraption players stand on, as their client sees it. With Create Fly the server sees players on a moving train
 * behind their real place (the train arrives late at the client), so the server can't always find the contraption below them.
 */
public class ReportedPosition
{
	private static final int MAX_AGE_TICKS = 40; // slow clients (under 20 FPS) tick less often than the server
	private static final Map<UUID, Report> reports = new ConcurrentHashMap<>();

	public record Report(int entityId, Vec3 local, int tick) {}
	public record Found(AbstractContraptionEntity contraption, Vec3 local) {}

	public static void report(ServerPlayer player, int entityId, Vec3 local)
	{
		if (entityId < 0) { reports.remove(player.getUUID()); return; } // the player got off
		if (!Double.isFinite(local.x) || !Double.isFinite(local.y) || !Double.isFinite(local.z) || local.lengthSqr() > 1.0e6) { return; }
		reports.put(player.getUUID(), new Report(entityId, local, player.level().getServer().getTickCount()));
	}

	public static @Nullable Found get(Entity entity)
	{
		if (!(entity instanceof ServerPlayer player)) { return null; }
		Report report = reports.get(player.getUUID());
		if (report == null) { return null; }
		if (player.level().getServer().getTickCount() - report.tick() > MAX_AGE_TICKS) { reports.remove(player.getUUID()); return null; }
		// only a contraption the server also sees near the player, so a client can't put its player anywhere
		if (player.level().getEntity(report.entityId()) instanceof AbstractContraptionEntity contraption && contraption.isAlive()
				&& contraption.distanceToSqr(player) < 64.0 * 64.0) { return new Found(contraption, report.local()); }
		return null;
	}

	public static void forget(ServerPlayer player)
	{
		reports.remove(player.getUUID());
	}
}
//?}
