package net.mt1006.mocap.mixin.fabric;

//? if >=1.21.1 {
import net.minecraft.server.level.ServerLevel;
//?}
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.mt1006.mocap.events.EntityEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class LivingEntityFabricMixin
{
	// Based on Forge LivingDropsEvent injection

	@Inject(method = "dropAllDeathLoot", at = @At("HEAD"), cancellable = true)
	//? if >=1.21.1 {
	private void atDropAllDeathLoot(ServerLevel serverLevel, DamageSource damageSource, CallbackInfo ci)
	//?} elif <1.21.1 {
	/*private void atDropAllDeathLoot(DamageSource damageSource, CallbackInfo ci)
	*///?}
	{
		if (EntityEvent.onEntityDrop((LivingEntity)(Object)this)) { ci.cancel(); }
	}
}
