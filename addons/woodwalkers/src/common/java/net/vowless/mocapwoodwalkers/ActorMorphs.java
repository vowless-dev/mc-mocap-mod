package net.vowless.mocapwoodwalkers;

//? if >=1.21.8 {
import dev.tocraft.walkers.api.PlayerShape;
import dev.tocraft.walkers.impl.ShapeDataProvider;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
//?} elif >=1.21.3 && <1.21.8 {
/*import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
*///?}
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
//? if <1.21.3 {
/*import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
*///?}
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.vowless.mocapwoodwalkers.mixin.EntityAccessor;
//? if <1.21.8 {
/*import tocraft.walkers.api.PlayerShape;
import tocraft.walkers.impl.ShapeDataProvider;
*///?}

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/** Things that Woodwalkers does in the tick of a player, which actors don't have. */
public class ActorMorphs
{
	private static final Set<Integer> REFRESH_TICKS = Set.of(1, 2, 3, 10, 20, 40);
	private static final int LAST_REFRESH_TICK = 40;
	private static final Map<ServerPlayer, Integer> TO_REFRESH = new WeakHashMap<>();

	public static void onEndTick(MinecraftServer server)
	{
		for (ServerLevel level : server.getAllLevels())
		{
			for (ServerPlayer player : level.players())
			{
				if (!isActor(player)) { continue; }
				LivingEntity shape = PlayerShape.getCurrentShape(player);
				if (shape != null) { updateShape(player, shape); }
			}
		}

		TO_REFRESH.entrySet().removeIf((entry) ->
		{
			if (entry.getKey().isRemoved()) { return true; }
			int tick = entry.getValue() + 1;
			entry.setValue(tick);
			if (REFRESH_TICKS.contains(tick)) { sendSizeAndPosition(entry.getKey()); }
			return tick >= LAST_REFRESH_TICK;
		});
	}

	/**
	 * Clients calculate the size before they load the NBT of the mob, and move the player when the size changes.
	 * It's corrected a few times, because they apply the morph after other packets that are already waiting, which
	 * takes longer on slow clients, and the game may still send a relative movement that is added to the position.
	 */
	public static void refreshOnClients(ServerPlayer actor)
	{
		TO_REFRESH.put(actor, 0);
	}

	private static void sendSizeAndPosition(ServerPlayer actor)
	{
		//? if >=1.21.8 {
		ServerChunkCache chunks = actor.level().getChunkSource();
		//?} elif <1.21.8 {
		/*ServerChunkCache chunks = actor.serverLevel().getChunkSource();
		*///?}
		// clients calculate the size again when they receive the pose
		//? if >=26.1 {
		chunks.sendToTrackingPlayers(actor, new ClientboundSetEntityDataPacket(actor.getId(),
		//?} elif <26.1 {
		/*chunks.broadcast(actor, new ClientboundSetEntityDataPacket(actor.getId(),
		*///?}
				List.of(SynchedEntityData.DataValue.create(EntityAccessor.getPoseAccessor(), actor.getPose()))));
		//? if >=26.1 {
		chunks.sendToTrackingPlayers(actor, ClientboundEntityPositionSyncPacket.of(actor));
		//?} elif <1.21.3 {
		/*chunks.broadcast(actor, new ClientboundTeleportEntityPacket(actor));
		*///?} elif >=1.21.3 && <26.1 {
		/*chunks.broadcast(actor, ClientboundEntityPositionSyncPacket.of(actor));
		*///?}
	}

	public static boolean isActor(ServerPlayer player)
	{
		//? if >=1.21.8 {
		return player.level().getServer().getPlayerList().getPlayer(player.getUUID()) != player;
		//?} elif <1.21.8 {
		/*return player.server.getPlayerList().getPlayer(player.getUUID()) != player;
		*///?}
	}

	/** Step sounds and attacks of the mob come from its own position. */
	public static void updateShape(ServerPlayer actor, LivingEntity shape)
	{
		shape.setPos(actor.position());
		shape.setYRot(actor.getYRot());
		shape.setXRot(actor.getXRot());
		shape.setYHeadRot(actor.getYHeadRot());
		shape.setShiftKeyDown(actor.isShiftKeyDown());
		shape.setPose(actor.getPose());
		//? if >=26.3 {
		shape.setPermanentlyInvulnerable(true);
		//?} elif <26.3 {
		/*shape.setInvulnerable(true);
		*///?}
		shape.setNoGravity(true);
		if (shape instanceof ShapeDataProvider provider) { provider.walkers$ShapedPlayer(actor.getId()); }
	}
}
