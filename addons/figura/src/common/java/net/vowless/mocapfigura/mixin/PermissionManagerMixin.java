package net.vowless.mocapfigura.mixin;

import net.vowless.mocapfigura.client.ActorAvatars;
import org.figuramc.figura.permissions.PermissionManager;
import org.figuramc.figura.permissions.PermissionPack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Pseudo // Figura is optional
@Mixin(value = PermissionManager.class, remap = false)
public class PermissionManagerMixin
{
	/** Actors have the permissions of the player whose avatar they wear, so blocking a player also blocks the actors. */
	@Inject(method = "get(Ljava/util/UUID;)Lorg/figuramc/figura/permissions/PermissionPack$PlayerPermissionPack;", at = @At("HEAD"), cancellable = true)
	private static void atGet(UUID id, CallbackInfoReturnable<PermissionPack.PlayerPermissionPack> cir)
	{
		UUID player = ActorAvatars.getPlayer(id);
		if (player != null && !player.equals(id)) { cir.setReturnValue(PermissionManager.get(player)); }
	}
}
