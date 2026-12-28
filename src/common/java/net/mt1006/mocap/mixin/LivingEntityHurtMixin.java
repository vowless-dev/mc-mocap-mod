//? if <1.21.1 {
/*package net.mt1006.mocap.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.mt1006.mocap.events.EntityEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/^* Mod loaders don't have an event called after dealing damage in this version. ^/
@Mixin(LivingEntity.class)
public class LivingEntityHurtMixin
{
	@Inject(method = "hurt", at = @At("RETURN"))
	private void afterHurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir)
	{
		if (cir.getReturnValue()) { EntityEvent.onEntityHurt((LivingEntity)(Object)this); } // false if it was blocked
	}
}

*///?}