package net.mt1006.mocap.mocap.recording;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.mt1006.mocap.mocap.actions.BlockData;
import net.mt1006.mocap.mocap.settings.Settings;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * Tracks data of blocks used by the recorded player (items in containers, text of signs, etc.).
 * Block is checked for as long as its menu is open or its text is edited.
 */
public class BlockDataTracker
{
	// they change every tick on their own, both while recording and in playback
	private static final List<String> TIMERS = List.of("lit_time_remaining", "lit_total_time", "cooking_time_spent", "cooking_total_time",
			"BurnTime", "CookTime", "CookTimeTotal", "BrewTime", "TransferCooldown", "ticks_since_song_started", "CookingTimes",
			"crafting_ticks_remaining");

	private final RecordingContext ctx;
	private final Map<BlockPos, TrackedBlock> trackedBlocks = new LinkedHashMap<>();
	private final Set<BlockPos> recordedBlocks = new HashSet<>();

	public BlockDataTracker(RecordingContext ctx)
	{
		this.ctx = ctx;
	}

	/** Called before the block is changed by player. */
	public void onUse(Level level, BlockPos pos)
	{
		if (!Settings.RECORD_BLOCK_DATA.val) { return; }
		track(level, pos);

		BlockState blockState = level.getBlockState(pos);
		if (blockState.getBlock() instanceof ChestBlock && blockState.getValue(ChestBlock.TYPE) != ChestType.SINGLE)
		{
			track(level, pos.relative(ChestBlock.getConnectedDirection(blockState)));
		}
	}

	private void track(Level level, BlockPos pos)
	{
		BlockEntity blockEntity = level.getBlockEntity(pos);
		if (blockEntity != null) { trackedBlocks.putIfAbsent(pos.immutable(), new TrackedBlock(level, getData(blockEntity))); }
	}

	/** Called when block is placed, but before it receives data from the item. */
	public void onPlace(Level level, BlockPos pos, BlockState blockState)
	{
		if (!Settings.RECORD_BLOCK_DATA.val || !blockState.hasBlockEntity()) { return; }
		trackedBlocks.put(pos.immutable(), new TrackedBlock(level, null));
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

	/** Called after the block was destroyed by an explosion. */
	public void onExplode(BlockPos pos, CompoundTag previousData)
	{
		trackedBlocks.remove(pos);
		record(pos, previousData, null);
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
		if (trackedBlocks.isEmpty()) { return; }

		boolean isMenuOpen = player.containerMenu != player.inventoryMenu;
		trackedBlocks.entrySet().removeIf((entry) ->
		{
			TrackedBlock trackedBlock = entry.getValue();
			BlockEntity blockEntity = trackedBlock.level.getBlockEntity(entry.getKey());
			if (blockEntity == null) { return true; }

			recordChange(entry.getKey(), trackedBlock, blockEntity);
			return !isMenuOpen && !(blockEntity instanceof SignBlockEntity sign && player.getUUID().equals(sign.getPlayerWhoMayEdit()));
		});
	}

	private void recordChange(BlockPos pos, TrackedBlock trackedBlock, BlockEntity blockEntity)
	{
		boolean isNew = (trackedBlock.data == null);
		CompoundTag oldData = isNew ? getDefaultData(blockEntity) : trackedBlock.data;
		CompoundTag newData = getData(blockEntity);
		trackedBlock.data = newData;

		if (!withoutTimers(newData).equals(withoutTimers(oldData))) { record(pos, isNew ? null : oldData, newData); }
		else if (isNew) { recordedBlocks.add(pos); } // there was nothing to restore before it was placed
	}

	private void record(BlockPos pos, @Nullable CompoundTag oldData, @Nullable CompoundTag newData)
	{
		// only the oldest data is needed to restore block on playback start
		ctx.addAction(new BlockData(pos, recordedBlocks.add(pos) ? oldData : null, newData));
	}

	private static CompoundTag getData(BlockEntity blockEntity)
	{
		return blockEntity.saveWithoutMetadata(blockEntity.getLevel().registryAccess());
	}

	private static CompoundTag getDefaultData(BlockEntity blockEntity)
	{
		BlockState blockState = blockEntity.getBlockState();
		BlockEntity defaultEntity = blockState.getBlock() instanceof EntityBlock block
				? block.newBlockEntity(blockEntity.getBlockPos(), blockState) : null;
		return defaultEntity != null ? defaultEntity.saveWithoutMetadata(blockEntity.getLevel().registryAccess()) : new CompoundTag();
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

		private TrackedBlock(Level level, @Nullable CompoundTag data)
		{
			this.level = level;
			this.data = data;
		}
	}
}
