package net.mt1006.mocap.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.mt1006.mocap.events.EntityEvent;
import net.mt1006.mocap.events.PlayerConnectionEvent;
import net.mt1006.mocap.mocap.recording.RecordingManager;
import net.mt1006.mocap.mocap.playing.playback.Knockback;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class LivingEntityMethodMixin
{
	@Inject(method = "knockback(DDDLnet/minecraft/world/damagesource/DamageSource;FZ)V", at = @At("HEAD"), cancellable = true)
	private void atKnockback(double power, double dirX, double dirZ, DamageSource source, float damage, boolean comesFromEffect, CallbackInfo ci)
	{
		if (Knockback.onKnockback((LivingEntity)(Object)this, power, dirX, dirZ, source)) { ci.cancel(); }
	}

	@Inject(method = "take", at = @At("HEAD"))
	private void atTake(Entity entity, int count, CallbackInfo ci)
	{
		if (RecordingManager.isActive()) { EntityEvent.onItemPickup((LivingEntity)(Object)this, entity, count); }
	}

	@Inject(method = "doPush", at = @At("HEAD"), cancellable = true)
	private void atDoPush(Entity entity, CallbackInfo ci)
	{
		if (!PlayerConnectionEvent.nocolPlayers.isEmpty() && (Object)this != entity)
		{
			//TODO: test
			if (PlayerConnectionEvent.nocolPlayers.contains(entity.getUUID())
					|| PlayerConnectionEvent.nocolPlayers.contains(((Entity)(Object)this).getUUID()))
			{
				ci.cancel();
			}
		}
	}
}
