//? if <1.21.4 {
/*package net.vowless.mocapcurios.mixin;

//? if >=1.20.6 && <1.21.4 {
import net.neoforged.neoforge.event.tick.EntityTickEvent;
//?} elif <1.20.6 {
/^import net.neoforged.neoforge.event.entity.living.LivingEvent;
^///?}
import net.vowless.mocapcurios.SlotAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.theillusivec4.curios.common.event.CuriosEventHandler;

@Mixin(value = CuriosEventHandler.class, remap = false)
public class CuriosEventHandlerMixin
{
	/^* Otherwise items of actors would work, for example a backpack would collect items into the real one. ^/
	@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
	//? if >=1.20.6 && <1.21.4 {
	private void skipActors(EntityTickEvent.Post event, CallbackInfo ci)
	//?} elif <1.20.6 {
	/^private void skipActors(LivingEvent.LivingTickEvent event, CallbackInfo ci)
	^///?}
	{
		if (SlotAccess.isActor(event.getEntity())) { ci.cancel(); }
	}
}

*///?}