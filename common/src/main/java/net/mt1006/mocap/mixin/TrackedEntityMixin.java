package net.mt1006.mocap.mixin;

import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.mt1006.mocap.mixin.fields.ServerEntityFields;
import net.mt1006.mocap.mocap.playing.HiddenEntities;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.server.level.ChunkMap$TrackedEntity")
public abstract class TrackedEntityMixin implements HiddenEntities.Refreshable
{
	@Shadow @Final Entity entity;
	@Shadow @Final ServerEntity serverEntity;

	@Shadow public abstract void removePlayer(ServerPlayer player);
	@Shadow public abstract void updatePlayer(ServerPlayer player);

	@Inject(method = "updatePlayer", at = @At("HEAD"), cancellable = true)
	private void atUpdatePlayer(ServerPlayer player, CallbackInfo ci)
	{
		if (!HiddenEntities.isHidden(entity)) { return; }
		removePlayer(player);
		ci.cancel();
	}

	@Override public void mocap$refresh(ServerLevel level)
	{
		level.players().forEach(this::updatePlayer);
	}

	@Override public void mocap$respawn(ServerLevel level)
	{
		// entity is sent with the last position known by clients, not the current one
		((ServerEntityFields)serverEntity).getPositionCodec().setBase(entity.trackingPosition());
		level.players().forEach((player) ->
		{
			removePlayer(player);
			updatePlayer(player);
		});
	}
}
