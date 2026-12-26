package net.mt1006.mocap.mocap.recording;

import java.util.Set;
import java.util.Iterator;
import java.util.HashSet;
import java.util.HashMap;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.mt1006.mocap.mocap.actions.PlaceBlockSilently;
import net.mt1006.mocap.mocap.playing.PlaybackManager;
import net.mt1006.mocap.mocap.settings.Settings;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tracks block changes which aren't made directly by the recorded player. By default only those caused by player's changes
 * (flowing water, redstone, falling sand, etc.), with "block_tracking_distance" all changes in that distance.
 */
public class BlockAreaTracker
{
	private final RecordingContext ctx;
	private final Map<BlockPos, PreviousBlock> changedBlocks = new LinkedHashMap<>();
	private record PreviousBlock(Level level, BlockState blockState, @Nullable CompoundTag data, boolean isInArea) {}

	private static final double MAX_EFFECT_DISTANCE = 128.0;
	private static final int MAX_CAUSES = 100000;
	private static final int MAX_FALL_HEIGHT = 384;

	// blocks changed by the player and everything that was changed because of them
	private final Set<BlockPos> causes = new HashSet<>();
	private final Map<BlockPos, BlockState> changedByPlayer = new HashMap<>(); // already recorded in this tick
	private @Nullable Level causesLevel = null;

	public BlockAreaTracker(RecordingContext ctx)
	{
		this.ctx = ctx;
	}

	public static void beforeSetBlock(Level level, BlockPos pos)
	{
		if (level.isClientSide() || (Settings.BLOCK_TRACKING_DISTANCE.val == 0.0 && !Settings.RECORD_BLOCK_EFFECTS.val)
				|| !RecordingManager.isActive() || PlaybackManager.isChangingWorld()) { return; }

		for (RecordingContext ctx : RecordingManager.allContexts())
		{
			if (ctx.getState() != RecordingContext.State.RECORDING) { continue; }
			boolean isInArea = isInRange(ctx, level, pos);
			if (isInArea || ctx.blockAreaTracker.canBeEffect(level, pos)) { ctx.blockAreaTracker.onChange(level, pos, isInArea); }
		}
	}

	public static boolean isInRange(RecordingContext ctx, Level level, BlockPos pos)
	{
		double distance = Settings.BLOCK_TRACKING_DISTANCE.val;
		if (distance == 0.0 || ctx.recordedPlayer.level() != level) { return false; }
		return distance < 0.0 || ctx.recordedPlayer.distanceToSqr(Vec3.atCenterOf(pos)) <= distance * distance;
	}

	/** Called when the player changes a block, everything next to it may change because of it. */
	public void onPlayerChange(Level level, BlockPos pos, @Nullable BlockState newState)
	{
		if (!Settings.RECORD_BLOCK_EFFECTS.val) { return; }
		if (causesLevel != level)
		{
			causes.clear();
			causesLevel = level;
		}
		addCause(pos.immutable());
		if (newState != null) { changedByPlayer.put(pos.immutable(), newState); }
	}

	private void addCause(BlockPos pos)
	{
		if (causes.size() < MAX_CAUSES) { causes.add(pos); }
	}

	private boolean canBeEffect(Level level, BlockPos pos)
	{
		// causes are checked at the end of the tick, as neighbors often change before the change made by the player is recorded
		return Settings.RECORD_BLOCK_EFFECTS.val && ctx.recordedPlayer.level() == level
				&& ctx.recordedPlayer.distanceToSqr(Vec3.atCenterOf(pos)) <= MAX_EFFECT_DISTANCE * MAX_EFFECT_DISTANCE;
	}

	private boolean isEffect(BlockPos pos, PreviousBlock previous)
	{
		if (causesLevel != previous.level || causes.isEmpty()) { return false; }
		for (BlockPos nearby : BlockPos.betweenClosed(pos.offset(-2, -2, -2), pos.offset(2, 2, 2)))
		{
			if (nearby.distManhattan(pos) <= 2 && causes.contains(nearby)) { return true; }
		}

		if (!(previous.level.getBlockState(pos).getBlock() instanceof FallingBlock)) { return false; }
		BlockPos.MutableBlockPos above = pos.mutable();
		for (int i = 0; i < MAX_FALL_HEIGHT; i++)
		{
			if (causes.contains(above.move(0, 1, 0))) { return true; }
		}
		return false;
	}

	private void onChange(Level level, BlockPos pos, boolean isInArea)
	{
		if (changedBlocks.containsKey(pos)) { return; }
		changedBlocks.put(pos.immutable(), new PreviousBlock(level, level.getBlockState(pos), BlockDataTracker.getDataToRestore(level, pos), isInArea));
	}

	public void onTick()
	{
		Map<BlockPos, PreviousBlock> changes = findRelevantChanges();
		changes.forEach((pos, previous) ->
		{
			BlockState newState = previous.level.getBlockState(pos);
			if (newState == previous.blockState || newState == changedByPlayer.get(pos)) { return; }

			boolean isSameBlock = newState.is(previous.blockState.getBlock());
			if (!isSameBlock && previous.data != null) { ctx.blockDataTracker.onDestroy(pos, previous.data); }
			ctx.addAction(new PlaceBlockSilently(previous.blockState, newState, pos));
			if (!isSameBlock) { ctx.blockDataTracker.onPlace(previous.level, pos, newState); }
		});
		changedByPlayer.clear();
	}

	/** Removes and returns changes to record, those which don't have anything to do with the player are dropped. */
	private Map<BlockPos, PreviousBlock> findRelevantChanges()
	{
		Map<BlockPos, PreviousBlock> relevant = new LinkedHashMap<>();
		Map<BlockPos, PreviousBlock> moving = new LinkedHashMap<>();
		boolean foundNew = true;
		while (foundNew && !changedBlocks.isEmpty())
		{
			foundNew = false;
			Iterator<Map.Entry<BlockPos, PreviousBlock>> iterator = changedBlocks.entrySet().iterator();
			while (iterator.hasNext())
			{
				Map.Entry<BlockPos, PreviousBlock> entry = iterator.next();
				BlockPos pos = entry.getKey();
				PreviousBlock previous = entry.getValue();
				boolean isEffect = isEffect(pos, previous);
				if (!isEffect && !previous.isInArea) { continue; }

				if (isEffect) { addCause(pos); }
				// blocks moved by pistons are recorded after they stop
				(previous.level.getBlockState(pos).is(Blocks.MOVING_PISTON) ? moving : relevant).put(pos, previous);
				iterator.remove();
				foundNew = true;
			}
		}
		changedBlocks.clear();
		changedBlocks.putAll(moving);
		return relevant;
	}
}
