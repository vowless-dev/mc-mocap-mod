package net.vowless.mocapwoodwalkers.mixin;

//? if >=1.21.8 {
import dev.tocraft.walkers.api.PlayerShape;
//?}
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.vowless.mocapwoodwalkers.ActorMorphs;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if <1.21.8 {
/*import tocraft.walkers.api.PlayerShape;
*///?}

/** Woodwalkers sends the morph to players who start seeing the actor, but not the right size. */
@Mixin(ServerEntity.class)
public class ServerEntityMixin
{
	@Shadow @Final private Entity entity;

	@Inject(method = "addPairing", at = @At("RETURN"))
	private void afterAddPairing(ServerPlayer player, CallbackInfo ci)
	{
		if (!(entity instanceof ServerPlayer actor) || !ActorMorphs.isActor(actor) || PlayerShape.getCurrentShape(actor) == null) { return; }
		ActorMorphs.refreshOnClients(actor);
	}
}
