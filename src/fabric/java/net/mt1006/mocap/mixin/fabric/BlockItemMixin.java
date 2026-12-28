package net.mt1006.mocap.mixin.fabric;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
//? if >=26.3 {
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
//?}
import net.mt1006.mocap.events.BlockInteractionEvent;
import net.mt1006.mocap.mocap.recording.RecordingManager;
//? if >=26.3 {
import net.mt1006.mocap.utils.DoubleBlockUtils;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public class BlockItemMixin
{
	@Inject(method = "placeBlock", at = @At(value = "HEAD"))
	private void atPlaceBlock(BlockPlaceContext blockPlaceContext, BlockState blockState, CallbackInfoReturnable<Boolean> cir)
	{
		if (RecordingManager.isActive() && !blockPlaceContext.getLevel().isClientSide())
		{
			BlockPos pos = blockPlaceContext.getClickedPos();

			BlockInteractionEvent.onBlockPlace(blockPlaceContext.getPlayer(),
					blockPlaceContext.getLevel().getBlockState(pos), blockState, pos);
//? if >=26.3 {

			// since 26.3 beds don't have their own item class; the other half is placed by the block itself
			if (blockState.hasProperty(BlockStateProperties.BED_PART))
			{
				DoubleBlockUtils.Half otherHalf = DoubleBlockUtils.getOtherHalf(pos, blockState);
				if (otherHalf != null)
				{
					BlockInteractionEvent.onSilentBlockPlace(blockPlaceContext.getPlayer(),
							blockPlaceContext.getLevel().getBlockState(otherHalf.pos()), otherHalf.state(), otherHalf.pos());
				}
			}
//?}
		}
	}
}
