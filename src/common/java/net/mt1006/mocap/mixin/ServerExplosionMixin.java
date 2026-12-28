//? if >=1.21.3 {
package net.mt1006.mocap.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.block.state.BlockState;
import net.mt1006.mocap.events.ExplosionEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=1.21.10 {
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//?}

import java.util.List;
import java.util.Map;

@Mixin(ServerExplosion.class)
public class ServerExplosionMixin
{
	@Unique private Map<BlockPos, BlockState> mocap_previousStates = Map.of();

	@Inject(method = "interactWithBlocks", at = @At("HEAD"))
	private void atInteractWithBlocks(List<BlockPos> blocks, CallbackInfo ci)
	{
		mocap_previousStates = ExplosionEvent.getStates(((ServerExplosion)(Object)this).level(), blocks);
	}

	@Inject(method = "explode", at = @At("RETURN"))
	//? if >=1.21.10 {
	private void atExplodeEnd(CallbackInfoReturnable<Integer> cir)
	//?} elif >=1.21.3 && <1.21.10 {
	/*private void atExplodeEnd(CallbackInfo ci)
	*///?}
	{
		ServerExplosion explosion = (ServerExplosion)(Object)this;
		ServerLevel level = explosion.level();
		ExplosionEvent.onExplosion(level, explosion.getDirectSourceEntity(), explosion.center(), explosion.radius(), mocap_previousStates);
	}
}

//?}