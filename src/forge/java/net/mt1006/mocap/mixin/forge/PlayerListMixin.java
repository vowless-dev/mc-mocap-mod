//? if >=1.20.2 {
package net.mt1006.mocap.mixin.forge;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
//? if >=1.21.1 {
import net.minecraft.world.entity.Entity;
//?}
import net.mt1006.mocap.events.EntityEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerList.class)
public class PlayerListMixin
{
	@Inject(method = "respawn", at = @At(value = "TAIL"))
	//? if >=1.21.1 {
	private void atRespawn(ServerPlayer player, boolean keepInventory, Entity.RemovalReason removalReason, CallbackInfoReturnable<ServerPlayer> cir)
	//?} elif >=1.20.2 && <1.21.1 {
	/*private void atRespawn(ServerPlayer player, boolean keepInventory, CallbackInfoReturnable<ServerPlayer> cir)
	*///?}
	{
		EntityEvent.onPlayerRespawn(player, cir.getReturnValue());
	}
}

//?}