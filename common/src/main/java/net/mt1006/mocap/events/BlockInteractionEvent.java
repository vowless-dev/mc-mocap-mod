package net.mt1006.mocap.events;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.mt1006.mocap.mocap.actions.*;
import net.mt1006.mocap.mocap.recording.RecordingManager;
import net.mt1006.mocap.utils.DoubleBlockUtils;

public class BlockInteractionEvent
{
	public static void onBlockBreak(Player player, BlockPos pos, BlockState blockState)
	{
		if (RecordingManager.isActive())
		{
			// the other half disappears on its own, but it needs to be recorded to be restored on playback start
			DoubleBlockUtils.Half otherHalf = DoubleBlockUtils.findOtherHalf(player.level(), pos, blockState);

			RecordingManager.byRecordedPlayer(player).forEach((ctx) ->
			{
				ctx.blockDataTracker.onRemove(player.level(), pos);
				ctx.addAction(new BreakBlock(blockState, pos));
				ctx.blockAreaTracker.onPlayerChange(player.level(), pos, blockState.getFluidState().createLegacyBlock());
				if (otherHalf != null)
				{
					BlockState stateAfter = otherHalf.state().getFluidState().createLegacyBlock();
					ctx.addAction(new PlaceBlockSilently(otherHalf.state(), stateAfter, otherHalf.pos()));
					ctx.blockAreaTracker.onPlayerChange(player.level(), otherHalf.pos(), stateAfter);
				}
			});
		}
	}

	public static void onBlockPlace(Player player, BlockState replacedBlock, BlockState placedBlock, BlockPos blockPos)
	{
		if (RecordingManager.isActive())
		{
			RecordingManager.byRecordedPlayer(player).forEach((ctx) ->
			{
				ctx.addAction(new PlaceBlock(replacedBlock, placedBlock, blockPos));
				ctx.blockAreaTracker.onPlayerChange(player.level(), blockPos, placedBlock);
				ctx.blockDataTracker.onPlace(player.level(), blockPos, placedBlock);
			});
		}
	}

	public static void onSilentBlockPlace(Player player, BlockState replacedBlock, BlockState placedBlock, BlockPos blockPos)
	{
		if (RecordingManager.isActive())
		{
			RecordingManager.byRecordedPlayer(player).forEach((ctx) ->
			{
				ctx.addAction(new PlaceBlockSilently(replacedBlock, placedBlock, blockPos));
				ctx.blockAreaTracker.onPlayerChange(player.level(), blockPos, placedBlock);
			});
		}
	}

	public static void onRightClickBlock(Player player, InteractionHand hand, BlockHitResult hitResult, boolean doesSneakBypassUse)
	{
		if (RecordingManager.isActive() && !usedOnShift(player, doesSneakBypassUse))
		{
			boolean isOffHand = (hand == InteractionHand.OFF_HAND);
			RecordingManager.byRecordedPlayer(player).forEach((ctx) ->
			{
				ctx.addAction(new RightClickBlock(hitResult, isOffHand));
				ctx.blockAreaTracker.onPlayerChange(player.level(), hitResult.getBlockPos(), null);
			});
		}
	}

	public static void onContainerClose(Player player, AbstractContainerMenu container)
	{
		if (RecordingManager.isActive() && (container instanceof ChestMenu || container instanceof ShulkerBoxMenu))
		{
			RecordingManager.byRecordedPlayer(player).forEach((ctx) -> ctx.addAction(CloseContainer.INSTANCE));
		}
	}

	private static boolean usedOnShift(Player player, boolean doesSneakBypassUse)
	{
		return player.isSecondaryUseActive()
				&& (!player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty())
				&& !doesSneakBypassUse;
	}
}
