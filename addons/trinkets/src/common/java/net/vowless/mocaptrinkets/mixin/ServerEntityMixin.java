//? if >=26.1 {
package net.vowless.mocaptrinkets.mixin;

import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.vowless.mocaptrinkets.SlotAccess;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerEntity.class)
public class ServerEntityMixin
{
	@Shadow @Final private Entity entity;

	/** Trinkets doesn't send cosmetic items to players who come later. */
	@Inject(method = "addPairing", at = @At("TAIL"))
	private void sendCosmetics(ServerPlayer player, CallbackInfo ci)
	{
		SlotAccess.sendToNewPlayer(entity, player);
	}
}

//?}