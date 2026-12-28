package net.mt1006.mocap.events;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.mt1006.mocap.mocap.actions.Explosion;
import net.mt1006.mocap.mocap.actions.PlaceBlockSilently;
import net.mt1006.mocap.mocap.playing.PlaybackManager;
import net.mt1006.mocap.mocap.recording.BlockDataTracker;
import net.mt1006.mocap.mocap.recording.RecordingContext;
import net.mt1006.mocap.mocap.recording.RecordingManager;
import net.mt1006.mocap.mocap.settings.Settings;
import net.mt1006.mocap.utils.DoubleBlockUtils;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ExplosionEvent
{
	private static final Map<BlockPos, CompoundTag> previousData = new HashMap<>();

	public static Map<BlockPos, BlockState> getStates(ServerLevel level, List<BlockPos> blocks)
	{
		Map<BlockPos, BlockState> states = new LinkedHashMap<>();
		previousData.clear();
		if (!RecordingManager.isActive() || !Settings.TRACK_EXPLOSIONS.val) { return states; }

		for (BlockPos pos : blocks)
		{
			BlockState state = level.getBlockState(pos);
			states.put(pos.immutable(), state);

			CompoundTag data = BlockDataTracker.getDataToRestore(level, pos);
			if (data != null) { previousData.put(pos.immutable(), data); }

			DoubleBlockUtils.Half otherHalf = DoubleBlockUtils.findOtherHalf(level, pos, state);
			if (otherHalf != null) { states.putIfAbsent(otherHalf.pos().immutable(), otherHalf.state()); }
		}
		return states;
	}

	public static void onExplosion(ServerLevel level, @Nullable Entity source, Vec3 center, float radius, Map<BlockPos, BlockState> previousStates)
	{
		if (!RecordingManager.isActive() || !Settings.TRACK_EXPLOSIONS.val) { return; }
		//? if >=26.1 {
		if (source != null && source.entityTags().contains(PlaybackManager.MOCAP_ENTITY_TAG)) { return; }
		//?} elif <26.1 {
		/*if (source != null && source.getTags().contains(PlaybackManager.MOCAP_ENTITY_TAG)) { return; }
		*///?}

		for (RecordingContext ctx : RecordingManager.allContexts())
		{
			double maxDistance = ctx.config.getEntityTrackingDistance();
			if (ctx.getState() != RecordingContext.State.RECORDING || ctx.recordedPlayer.level() != level
					|| (maxDistance >= 0.0 && ctx.recordedPlayer.distanceToSqr(center) > maxDistance * maxDistance))
			{
				continue;
			}

			ctx.addAction(new Explosion(center, radius));
			previousStates.forEach((pos, state) ->
			{
				BlockState newState = level.getBlockState(pos);
				if (newState == state) { return; }

				CompoundTag data = previousData.get(pos);
				if (data != null) { ctx.blockDataTracker.onDestroy(pos, data); }
				ctx.addAction(new PlaceBlockSilently(state, newState, pos));
				ctx.blockAreaTracker.onPlayerChange(level, pos, newState);
			});
			return; // like entities, it's only recorded once when multiple players are recorded
		}
	}
}
