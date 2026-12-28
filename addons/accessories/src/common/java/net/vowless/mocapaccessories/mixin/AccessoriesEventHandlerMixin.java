package net.vowless.mocapaccessories.mixin;

//? if >=1.21.5 {
import io.wispforest.accessories.impl.event.AccessoriesEventHandler;
//?} elif <1.21.5 {
/*import io.wispforest.accessories.impl.AccessoriesEventHandler;
*///?}
import net.minecraft.world.entity.LivingEntity;
import net.vowless.mocapaccessories.SlotAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AccessoriesEventHandler.class, remap = false)
public class AccessoriesEventHandlerMixin
{
	/** Otherwise items of actors would work, on Fabric actors aren't ticked anyway. */
	@Inject(method = "onLivingEntityTick", at = @At("HEAD"), cancellable = true)
	private static void skipActors(LivingEntity entity, CallbackInfo ci)
	{
		if (SlotAccess.isActor(entity)) { ci.cancel(); }
	}
}
