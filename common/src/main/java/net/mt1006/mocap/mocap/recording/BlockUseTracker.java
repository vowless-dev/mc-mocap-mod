package net.mt1006.mocap.mocap.recording;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.mt1006.mocap.events.BlockInteractionEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Tracks block changes caused by right-clicking - either by using an item (stripping logs, tilling, bone meal, buckets)
 * or by interacting with a block (doors, levers, lighting TNT). The first ones aren't repeated by playback at all,
 * and for both it allows to restore their previous state at the playback start.
 */
public class BlockUseTracker
{
	private static @Nullable ServerPlayer user = null;
	private static @Nullable Item item = null;
	private static @Nullable BlockState previousState = null;
	private static @Nullable CompoundTag previousData = null;
	private static int setBlockDepth = 0;

	public static void onUseStart(ServerPlayer player, Item usedItem)
	{
		if (!RecordingManager.isRecordedPlayer(player)) { return; }
		RecordingManager.byRecordedPlayer(player).forEach((ctx) -> ctx.onHandUsed(false));
		user = player;
		item = usedItem;
		setBlockDepth = 0;
	}

	public static void onBlockUse(ServerPlayer player, Level level, BlockPos pos)
	{
		if (!RecordingManager.isRecordedPlayer(player)) { return; }
		RecordingManager.byRecordedPlayer(player).forEach((ctx) -> ctx.blockDataTracker.onUse(level, pos));
	}

	public static void onUseEnd()
	{
		user = null;
	}

	public static void beforeSetBlock(Level level, BlockPos pos)
	{
		if (user == null || user.level() != level) { return; }

		// changes caused by other changes (e.g. neighbor updates) will also happen during playback
		if (setBlockDepth++ == 0)
		{
			previousState = level.getBlockState(pos);
			previousData = BlockDataTracker.getDataToRestore(level, pos);
		}
	}

	public static void afterSetBlock(Level level, BlockPos pos)
	{
		if (user == null || user.level() != level || setBlockDepth == 0) { return; }
		if (--setBlockDepth != 0 || previousState == null) { return; }

		BlockState newState = level.getBlockState(pos);
		boolean isPlacedBlock = item instanceof BlockItem blockItem && newState.is(blockItem.getBlock()); // recorded separately
		if (newState != previousState && !isPlacedBlock)
		{
			// other mods can move blocks together with their contents
			BlockPos blockPos = pos.immutable();
			CompoundTag data = previousData;
			boolean isSameBlock = newState.is(previousState.getBlock());

			if (!isSameBlock && data != null)
			{
				RecordingManager.byRecordedPlayer(user).forEach((ctx) -> ctx.blockDataTracker.onDestroy(blockPos, data));
			}
			BlockInteractionEvent.onSilentBlockPlace(user, previousState, newState, blockPos);
			if (!isSameBlock)
			{
				RecordingManager.byRecordedPlayer(user).forEach((ctx) -> ctx.blockDataTracker.onPlace(level, blockPos, newState));
			}
		}
		previousState = null;
	}
}
