package net.mt1006.mocap.mocap.recording;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.mt1006.mocap.mocap.actions.BlockData;
import net.mt1006.mocap.mocap.playing.PlaybackManager;
import net.mt1006.mocap.mocap.settings.Settings;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * Tracks data of blocks (items in containers, text of signs, etc.) - of those used by the recorded player, containers
 * connected to them with hoppers, and if "block_tracking_distance" is set, of all blocks in that distance.
 */
public class BlockDataTracker
{
	// they change every tick on their own, both while recording and in playback
	private static final List<String> TIMERS = List.of("lit_time_remaining", "lit_total_time", "cooking_time_spent", "cooking_total_time",
			"BurnTime", "CookTime", "CookTimeTotal", "BrewTime", "TransferCooldown", "ticks_since_song_started", "CookingTimes",
			"crafting_ticks_remaining");
	private static final int MAX_CONNECTED_BLOCKS = 64;
	private static final int MAX_AREA = 128;

	private final RecordingContext ctx;
	private final Map<BlockPos, TrackedBlock> trackedBlocks = new LinkedHashMap<>();
	private final Set<BlockPos> recordedBlocks = new HashSet<>();

	public BlockDataTracker(RecordingContext ctx)
	{
		this.ctx = ctx;
	}

	/** Called every time when game marks data of a block as changed. */
	public static void onDataChange(Level level, BlockPos pos)
	{
		if (level.isClientSide() || !RecordingManager.isActive() || PlaybackManager.isChangingWorld()) { return; }
		for (RecordingContext ctx : RecordingManager.allContexts())
		{
			TrackedBlock trackedBlock = ctx.blockDataTracker.trackedBlocks.get(pos);
			if (trackedBlock != null && trackedBlock.level == level) { trackedBlock.needsCheck = true; }
		}
	}

	/** Called before the block is changed by player. */
	public void onUse(Level level, BlockPos pos)
	{
		if (!Settings.RECORD_BLOCK_DATA.val) { return; }

		Queue<BlockPos> queue = new ArrayDeque<>(List.of(pos.immutable()));
		Set<BlockPos> visited = new HashSet<>(queue);
		while (!queue.isEmpty() && visited.size() <= MAX_CONNECTED_BLOCKS)
		{
			BlockPos current = queue.remove();
			BlockEntity blockEntity = level.getBlockEntity(current);
			if (blockEntity == null) { continue; }
			track(level, current, blockEntity);

			for (BlockPos connected : getConnected(level, current, blockEntity))
			{
				if (visited.add(connected)) { queue.add(connected); }
			}
		}

		TrackedBlock trackedBlock = trackedBlocks.get(pos);
		if (trackedBlock != null) { trackedBlock.isUsed = true; }
	}

	/** The other half of a chest and containers which items can be moved to or from. */
	private static List<BlockPos> getConnected(Level level, BlockPos pos, BlockEntity blockEntity)
	{
		List<BlockPos> connected = new ArrayList<>();
		BlockState blockState = level.getBlockState(pos);
		if (blockState.getBlock() instanceof ChestBlock && blockState.getValue(ChestBlock.TYPE) != ChestType.SINGLE)
		{
			connected.add(pos.relative(ChestBlock.getConnectedDirection(blockState)));
		}
		if (!(blockEntity instanceof Container)) { return connected; }

		boolean isHopper = blockState.getBlock() instanceof HopperBlock;
		for (Direction direction : Direction.values())
		{
			BlockPos neighbor = pos.relative(direction);
			if (isHopper || level.getBlockState(neighbor).getBlock() instanceof HopperBlock) { connected.add(neighbor); }
		}
		return connected;
	}

	private void track(Level level, BlockPos pos, BlockEntity blockEntity)
	{
		if (!trackedBlocks.containsKey(pos)) { trackedBlocks.put(pos.immutable(), new TrackedBlock(level, getData(blockEntity))); }
	}

	/** Called when block is placed, but before it receives data from the item. */
	public void onPlace(Level level, BlockPos pos, BlockState blockState)
	{
		if (!Settings.RECORD_BLOCK_DATA.val || !blockState.hasBlockEntity()) { return; }
		TrackedBlock trackedBlock = new TrackedBlock(level, null);
		trackedBlock.isUsed = true;
		trackedBlocks.put(pos.immutable(), trackedBlock);
	}

	/** Called before the block is removed. */
	public void onRemove(Level level, BlockPos pos)
	{
		BlockEntity blockEntity = Settings.RECORD_BLOCK_DATA.val ? level.getBlockEntity(pos) : null;
		if (blockEntity == null) { return; }

		TrackedBlock trackedBlock = trackedBlocks.remove(pos);
		if (trackedBlock != null) { recordChange(pos, trackedBlock, blockEntity); }

		CompoundTag data = getDataToRestore(level, pos);
		if (data != null) { record(pos, data, null); }
	}

	/** Called after the block was destroyed by something else than the player. */
	public void onDestroy(BlockPos pos, CompoundTag previousData)
	{
		TrackedBlock trackedBlock = trackedBlocks.remove(pos);
		record(pos, trackedBlock != null && trackedBlock.data != null ? trackedBlock.data : previousData, null);
	}

	/** Returns null if there is no data or if it's the same as of a newly placed block. */
	public static @Nullable CompoundTag getDataToRestore(Level level, BlockPos pos)
	{
		BlockEntity blockEntity = Settings.RECORD_BLOCK_DATA.val ? level.getBlockEntity(pos) : null;
		if (blockEntity == null) { return null; }

		CompoundTag data = getData(blockEntity);
		return data.equals(getDefaultData(blockEntity)) ? null : data;
	}

	public void onTick(Player player)
	{
		if (Settings.BLOCK_TRACKING_DISTANCE.val != 0.0 && Settings.RECORD_BLOCK_DATA.val && ctx.getTick() % 20 == 1) { trackArea(player); }

		boolean isMenuOpen = player.containerMenu != player.inventoryMenu;
		trackedBlocks.entrySet().removeIf((entry) ->
		{
			TrackedBlock trackedBlock = entry.getValue();
			if (!trackedBlock.isUsed && !trackedBlock.needsCheck) { return false; }

			BlockEntity blockEntity = trackedBlock.level.getBlockEntity(entry.getKey());
			if (blockEntity == null) { return true; }

			recordChange(entry.getKey(), trackedBlock, blockEntity);
			trackedBlock.needsCheck = false;
			trackedBlock.isUsed = isMenuOpen || (blockEntity instanceof SignBlockEntity sign && player.getUUID().equals(sign.getPlayerWhoMayEdit()));
			return false;
		});
	}

	private void trackArea(Player player)
	{
		if (!(player.level() instanceof ServerLevel level)) { return; }
		double distance = Settings.BLOCK_TRACKING_DISTANCE.val;
		int radius = (int)(distance < 0.0 ? MAX_AREA : Math.min(distance, MAX_AREA));
		BlockPos center = player.blockPosition();

		for (int x = (center.getX() - radius) >> 4; x <= (center.getX() + radius) >> 4; x++)
		{
			for (int z = (center.getZ() - radius) >> 4; z <= (center.getZ() + radius) >> 4; z++)
			{
				LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
				if (chunk == null) { continue; }
				chunk.getBlockEntities().forEach((pos, blockEntity) ->
				{
					if (BlockAreaTracker.isInRange(ctx, level, pos)) { track(level, pos, blockEntity); }
				});
			}
		}
	}

	private void recordChange(BlockPos pos, TrackedBlock trackedBlock, BlockEntity blockEntity)
	{
		boolean isNew = (trackedBlock.data == null);
		CompoundTag oldData = isNew ? getDefaultData(blockEntity) : trackedBlock.data;
		CompoundTag newData = getData(blockEntity);

		if (!withoutTimers(newData).equals(withoutTimers(oldData))) { record(pos, isNew ? null : oldData, newData); }
		else if (isNew) { recordedBlocks.add(pos); } // there was nothing to restore before it was placed
		trackedBlock.data = newData;
	}

	private void record(BlockPos pos, @Nullable CompoundTag oldData, @Nullable CompoundTag newData)
	{
		// only the oldest data is needed to restore block on playback start
		ctx.addAction(new BlockData(pos, recordedBlocks.add(pos) ? oldData : null, newData));
	}

	private static CompoundTag getData(BlockEntity blockEntity)
	{
		//? if >=1.20.6 {
		return blockEntity.saveWithoutMetadata(blockEntity.getLevel().registryAccess());
		//?} elif <1.20.6 {
		/*return blockEntity.saveWithoutMetadata();
		*///?}
	}

	private static CompoundTag getDefaultData(BlockEntity blockEntity)
	{
		BlockState blockState = blockEntity.getBlockState();
		BlockEntity defaultEntity = blockState.getBlock() instanceof EntityBlock block
				? block.newBlockEntity(blockEntity.getBlockPos(), blockState) : null;
		//? if >=1.20.6 {
		return defaultEntity != null ? defaultEntity.saveWithoutMetadata(blockEntity.getLevel().registryAccess()) : new CompoundTag();
		//?} elif <1.20.6 {
		/*return defaultEntity != null ? defaultEntity.saveWithoutMetadata() : new CompoundTag();
		*///?}
	}

	private static CompoundTag withoutTimers(CompoundTag data)
	{
		CompoundTag copy = data.copy();
		TIMERS.forEach(copy::remove);
		return copy;
	}

	private static class TrackedBlock
	{
		private final Level level;
		private @Nullable CompoundTag data; // null if it was just placed
		private boolean isUsed = false; // checked every tick
		private boolean needsCheck = false;

		private TrackedBlock(Level level, @Nullable CompoundTag data)
		{
			this.level = level;
			this.data = data;
		}
	}
}
