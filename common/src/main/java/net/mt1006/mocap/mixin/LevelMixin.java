package net.mt1006.mocap.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.mt1006.mocap.mocap.recording.BlockAreaTracker;
import net.mt1006.mocap.mocap.recording.BlockUseTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public class LevelMixin
{
	private static final String SET_BLOCK = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z";

	@Inject(method = SET_BLOCK, at = @At("HEAD"))
	private void atSetBlock(BlockPos pos, BlockState state, int flags, int limit, CallbackInfoReturnable<Boolean> cir)
	{
		BlockAreaTracker.beforeSetBlock((Level)(Object)this, pos);
		BlockUseTracker.beforeSetBlock((Level)(Object)this, pos);
	}

	@Inject(method = SET_BLOCK, at = @At("RETURN"))
	private void atSetBlockEnd(BlockPos pos, BlockState state, int flags, int limit, CallbackInfoReturnable<Boolean> cir)
	{
		BlockUseTracker.afterSetBlock((Level)(Object)this, pos);
	}
}
