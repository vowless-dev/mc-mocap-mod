package net.mt1006.mocap.mocap.playing.playback;

import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.mt1006.mocap.api.v1.controller.config.MocapPlaybackConfig;
import net.mt1006.mocap.api.v1.extension.MocapPositionTransformer;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapBasicActionContext;
import net.mt1006.mocap.api.v1.modifiers.MocapModifiers;

public class PreExecuteContext implements MocapBasicActionContext
{
	private final MocapRecordingData recordingData;
	private final Entity entity;
	private final ServerLevel level;
	private final MocapPlaybackConfig config;
	private final MocapModifiers modifiers;
	private final MocapPositionTransformer transformer;

	private static final int RESTORE_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;
	private final Map<BlockPos, BlockState> blocksToRestore = new LinkedHashMap<>();
	private final List<Runnable> tasksAfterRestoring = new ArrayList<>();

	public PreExecuteContext(MocapRecordingData recordingData, Entity entity, ServerLevel level,
							 MocapPlaybackConfig config, MocapModifiers modifiers, MocapPositionTransformer transformer)
	{
		this.recordingData = recordingData;
		this.entity = entity;
		this.level = level;
		this.config = config;
		this.modifiers = modifiers;
		this.transformer = transformer;
	}

	/** Actions are initialized from the last one, so only the oldest state of a block is used. */
	public void restoreBlock(BlockPos pos, BlockState state)
	{
		blocksToRestore.put(pos.immutable(), state);
	}

	public void afterRestoring(Runnable task)
	{
		tasksAfterRestoring.add(task);
	}

	/** Blocks can't react to each other (e.g. pistons and redstone) until all of them are restored. */
	public void restoreBlocks()
	{
		// a removed piston head breaks its piston if it's still extended
		restoreBlocks(false);
		restoreBlocks(true);
		restoreBlocks(false); // some blocks change right after being placed
		restoreBlocks(true);
		tasksAfterRestoring.forEach(Runnable::run);

		blocksToRestore.forEach((pos, state) ->
		{
			level.updateNeighborsAt(pos, state.getBlock());
			state.updateNeighbourShapes(level, pos, Block.UPDATE_ALL);
		});
		blocksToRestore.clear();
		tasksAfterRestoring.clear();
	}

	private void restoreBlocks(boolean pistonHeads)
	{
		blocksToRestore.forEach((pos, state) ->
		{
			BlockState currentState = level.getBlockState(pos);
			if (currentState != state && currentState.is(Blocks.PISTON_HEAD) == pistonHeads) { level.setBlock(pos, state, RESTORE_FLAGS); }
		});
	}

	@Override public MocapRecordingData getRecordingData()
	{
		return recordingData;
	}

	@Override public Entity getEntity()
	{
		return entity;
	}

	@Override public Entity getMainEntity()
	{
		return entity;
	}

	@Override public ServerLevel getLevel()
	{
		return level;
	}

	@Override public MocapPlaybackConfig getConfig()
	{
		return config;
	}

	@Override public MocapModifiers getModifiers()
	{
		return modifiers;
	}

	@Override public MocapPositionTransformer getTransformer()
	{
		return transformer;
	}
}
