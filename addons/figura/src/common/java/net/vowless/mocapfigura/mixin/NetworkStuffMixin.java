package net.vowless.mocapfigura.mixin;

import net.vowless.mocapfigura.client.ActorAvatars;
import org.figuramc.figura.backend2.NetworkStuff;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo // Figura is optional
@Mixin(value = NetworkStuff.class, remap = false)
public class NetworkStuffMixin
{
	/** It's also called without a connection to the backend, or if the avatar isn't uploaded. */
	@Inject(method = "sendPing", at = @At("HEAD"))
	private static void atSendPing(int id, boolean sync, byte[] data, CallbackInfo ci)
	{
		ActorAvatars.sendPing(id, data);
	}
}
