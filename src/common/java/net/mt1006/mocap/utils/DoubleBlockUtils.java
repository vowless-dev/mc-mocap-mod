package net.mt1006.mocap.utils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.jetbrains.annotations.Nullable;

/** Blocks made of two halves (doors, beds, tall plants), where changing one half also changes the other one. */
public class DoubleBlockUtils
{
	public record Half(BlockPos pos, BlockState state) {}

	/** Returns position and expected state of the other half or null if it isn't a double block. */
	public static @Nullable Half getOtherHalf(BlockPos pos, BlockState state)
	{
		if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF))
		{
			boolean isLower = state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER;
			return new Half(isLower ? pos.above() : pos.below(),
					state.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, isLower ? DoubleBlockHalf.UPPER : DoubleBlockHalf.LOWER));
		}

		if (state.hasProperty(BlockStateProperties.BED_PART) && state.hasProperty(BlockStateProperties.HORIZONTAL_FACING))
		{
			boolean isFoot = state.getValue(BlockStateProperties.BED_PART) == BedPart.FOOT;
			Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
			return new Half(pos.relative(isFoot ? facing : facing.getOpposite()),
					state.setValue(BlockStateProperties.BED_PART, isFoot ? BedPart.HEAD : BedPart.FOOT));
		}
		return null;
	}

	/** Returns position and actual state of the other half or null if it isn't a (complete) double block. */
	public static @Nullable Half findOtherHalf(BlockGetter level, BlockPos pos, BlockState state)
	{
		Half expected = getOtherHalf(pos, state);
		if (expected == null) { return null; }

		BlockState actualState = level.getBlockState(expected.pos);
		if (!actualState.is(state.getBlock())) { return null; }

		Half reversed = getOtherHalf(expected.pos, actualState);
		return reversed != null && reversed.pos.equals(pos) ? new Half(expected.pos, actualState) : null;
	}
}
