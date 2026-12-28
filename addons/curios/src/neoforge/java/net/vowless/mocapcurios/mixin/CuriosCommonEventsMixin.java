//? if >=1.21.4 {
package net.vowless.mocapcurios.mixin;

import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.vowless.mocapcurios.SlotAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.theillusivec4.curios.common.CuriosCommonEvents;

@Mixin(value = CuriosCommonEvents.class, remap = false)
public class CuriosCommonEventsMixin
{
	/** Otherwise items of actors would work, for example a backpack would collect items into the real one. */
	@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
	private void skipActors(EntityTickEvent.Post event, CallbackInfo ci)
	{
		if (SlotAccess.isActor(event.getEntity())) { ci.cancel(); }
	}
}

//?}