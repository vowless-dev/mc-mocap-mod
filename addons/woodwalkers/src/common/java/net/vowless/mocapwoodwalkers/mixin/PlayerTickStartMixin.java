package net.vowless.mocapwoodwalkers.mixin;

import net.minecraft.world.entity.player.Player;
import net.vowless.mocapwoodwalkers.MorphEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Woodwalkers does everything at the head of this method. The priority makes this run before it. */
@Mixin(value = Player.class, priority = 1)
public class PlayerTickStartMixin
{
	@Inject(method = "tick", at = @At("HEAD"))
	private void atTick(CallbackInfo ci)
	{
		MorphEffects.begin((Player)(Object)this);
	}
}
