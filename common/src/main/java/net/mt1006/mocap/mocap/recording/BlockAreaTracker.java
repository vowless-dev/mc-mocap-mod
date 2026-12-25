package net.mt1006.mocap.mocap.recording;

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

/** Tracks all block changes around the recorded player, no matter what caused them - flowing water, redstone, other players, etc. */
public class BlockAreaTracker
{
	private final RecordingContext ctx;
	private final Map<BlockPos, PreviousBlock> changedBlocks = new LinkedHashMap<>();
	private record PreviousBlock(Level level, BlockState blockState, @Nullable CompoundTag data) {}

	public BlockAreaTracker(RecordingContext ctx)
	{
		this.ctx = ctx;
	}

	public static void beforeSetBlock(Level level, BlockPos pos)
	{
		if (level.isClientSide() || Settings.BLOCK_TRACKING_DISTANCE.val == 0.0
				|| !RecordingManager.isActive() || PlaybackManager.isChangingWorld()) { return; }

		for (RecordingContext ctx : RecordingManager.allContexts())
		{
			if (ctx.getState() == RecordingContext.State.RECORDING && isInRange(ctx, level, pos)) { ctx.blockAreaTracker.onChange(level, pos); }
		}
	}

	public static boolean isInRange(RecordingContext ctx, Level level, BlockPos pos)
	{
		double distance = Settings.BLOCK_TRACKING_DISTANCE.val;
		if (distance == 0.0 || ctx.recordedPlayer.level() != level) { return false; }
		return distance < 0.0 || ctx.recordedPlayer.distanceToSqr(Vec3.atCenterOf(pos)) <= distance * distance;
	}

	private void onChange(Level level, BlockPos pos)
	{
		if (changedBlocks.containsKey(pos)) { return; }
		changedBlocks.put(pos.immutable(), new PreviousBlock(level, level.getBlockState(pos), BlockDataTracker.getDataToRestore(level, pos)));
	}

	public void onTick()
	{
		if (changedBlocks.isEmpty()) { return; }
		changedBlocks.forEach((pos, previous) ->
		{
			BlockState newState = previous.level.getBlockState(pos);
			if (newState == previous.blockState) { return; }

			boolean isSameBlock = newState.is(previous.blockState.getBlock());
			if (!isSameBlock && previous.data != null) { ctx.blockDataTracker.onDestroy(pos, previous.data); }
			ctx.addAction(new PlaceBlockSilently(previous.blockState, newState, pos));
			if (!isSameBlock) { ctx.blockDataTracker.onPlace(previous.level, pos, newState); }
		});
		changedBlocks.clear();
	}
}
