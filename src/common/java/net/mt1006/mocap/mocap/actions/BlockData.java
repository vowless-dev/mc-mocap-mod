package net.mt1006.mocap.mocap.actions;

//? if <1.20.4 {
/*import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
*///?}
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
//? if >=1.21.8 {
import net.minecraft.util.ProblemReporter;
//?}
import net.minecraft.world.Clearable;
//? if >=1.20.4 {
import net.minecraft.world.RandomizableContainer;
//?}
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.8 {
import net.minecraft.world.level.storage.TagValueInput;
//?}
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapBasicActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapBlockAction;
import net.mt1006.mocap.mocap.playing.playback.PreExecuteContext;
import net.mt1006.mocap.mocap.settings.Settings;
import net.mt1006.mocap.utils.Utils;
import org.jetbrains.annotations.Nullable;

/** Data stored inside a block, e.g. items in a chest or text of a sign. */
public class BlockData implements MocapBlockAction
{
	private final BlockPos blockPos;
	private final @Nullable String previousNbt; // null if it's not the first change of this block or if it was just placed
	private final @Nullable String newNbt; // null if block is about to be removed

	public BlockData(BlockPos blockPos, @Nullable CompoundTag previousNbt, @Nullable CompoundTag newNbt)
	{
		this.blockPos = blockPos;
		this.previousNbt = previousNbt != null ? previousNbt.toString() : null;
		this.newNbt = newNbt != null ? newNbt.toString() : null;
	}

	public BlockData(Reader reader)
	{
		blockPos = reader.readBlockPos();
		previousNbt = reader.readBoolean() ? reader.readString() : null;
		newNbt = reader.readBoolean() ? reader.readString() : null;
	}

	@Override public void write(Writer writer, MocapRecordingData data)
	{
		writer.addBlockPos(blockPos);
		writeNbt(writer, previousNbt);
		writeNbt(writer, newNbt);
	}

	private static void writeNbt(Writer writer, @Nullable String nbt)
	{
		writer.addBoolean(nbt != null);
		if (nbt != null) { writer.addString(nbt); }
	}

	@Override public void initBlocks(MocapBasicActionContext ctx)
	{
		// without clearing it, items would drop when the block is replaced with the one from before the recording
		apply(ctx, null);
		if (previousNbt != null && ctx instanceof PreExecuteContext preCtx) { preCtx.afterRestoring(() -> apply(ctx, previousNbt)); }
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (newNbt == null && ctx.getConfig().getDropFromBlocks()) { return Result.IGNORED; }
		return apply(ctx, newNbt) ? Result.OK : Result.IGNORED;
	}

	private boolean apply(MocapBasicActionContext ctx, @Nullable String nbt)
	{
		if (!Settings.PLAY_BLOCK_DATA.val) { return false; }

		boolean applied = false;
		for (BlockPos pos : ctx.getTransformer().transformBlockPos(blockPos, ctx.getConfig().getBlockAllowScaled()))
		{
			BlockEntity blockEntity = ctx.getLevel().getBlockEntity(pos);
			if (blockEntity == null) { continue; }

			clear(blockEntity);
			if (nbt != null) { load(blockEntity, ctx.getLevel(), nbt); }

			blockEntity.setChanged();
			BlockState blockState = ctx.getLevel().getBlockState(pos);
			ctx.getLevel().sendBlockUpdated(pos, blockState, blockState, 3);
			applied = true;
		}
		return applied;
	}

	private static void clear(BlockEntity blockEntity)
	{
		// not generated loot would appear after clearing
		//? if >=1.20.4 {
		if (blockEntity instanceof RandomizableContainer container) { container.setLootTable(null); }
		//?} elif <1.20.4 {
		/*if (blockEntity instanceof RandomizableContainerBlockEntity container) { container.setLootTable(null, 0); }
		*///?}
		if (blockEntity instanceof Clearable clearable) { clearable.clearContent(); }
	}

	private static void load(BlockEntity blockEntity, Level level, String nbt)
	{
		try
		{
			CompoundTag tag = Utils.nbtFromString(nbt);
			//? if >=1.21.8 {
			blockEntity.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), tag));
			//?} elif <1.20.6 {
			/*blockEntity.load(tag);
			*///?} elif >=1.20.6 && <1.21.8 {
			/*blockEntity.loadWithComponents(tag, level.registryAccess());
			*///?}
		}
		catch (Exception e)
		{
			Utils.exception(e, "Exception occurred when loading block data!");
		}
	}
}
