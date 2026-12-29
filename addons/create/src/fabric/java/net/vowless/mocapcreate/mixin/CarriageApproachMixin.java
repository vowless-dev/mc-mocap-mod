//? if >=1.21.11 {
package net.vowless.mocapcreate.mixin;

import com.zurrtum.create.content.trains.entity.CarriageSyncData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * The client moves a carriage only a part of the way to its last place from the server in every tick, so it's a few ticks
 * behind. When places arrive every tick (see TrainSync), it can go half of the way, then it's only about one tick behind.
 */
@Mixin(value = CarriageSyncData.class, remap = false)
public class CarriageApproachMixin
{
	@Unique private static final int QUICK_SCORE = 3, MAX_SCORE = 6; // a late place doesn't end it at once
	@Unique private static final float QUICK_PART = 0.5f;
	@Shadow private int ticksSince;
	@Unique private int mocap$freshScore = 0;

	@ModifyVariable(method = "approach", at = @At("HEAD"), argsOnly = true)
	private float closerWhenFresh(float partial)
	{
		mocap$freshScore = ticksSince == 0 ? Math.min(mocap$freshScore + 1, MAX_SCORE) : Math.max(mocap$freshScore - 1, 0);
		return mocap$freshScore >= QUICK_SCORE ? Math.max(partial, QUICK_PART) : partial;
	}
}
//?}
