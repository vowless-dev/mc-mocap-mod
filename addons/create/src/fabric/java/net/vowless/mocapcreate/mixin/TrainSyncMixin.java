//? if >=1.21.11 {
package net.vowless.mocapcreate.mixin;

import com.zurrtum.create.content.trains.entity.Train;
import net.vowless.mocapcreate.TrainSync;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** See TrainSync. */
@Mixin(value = Train.class, remap = false)
public class TrainSyncMixin
{
	@Inject(method = "shouldCarriageSyncThisTick", at = @At("HEAD"), cancellable = true)
	private void syncEveryTick(long time, int updateInterval, CallbackInfoReturnable<Boolean> cir)
	{
		if (TrainSync.syncEveryTick(((Train)(Object)this).id)) { cir.setReturnValue(true); }
	}
}
//?}
