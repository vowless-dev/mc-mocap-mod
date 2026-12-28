//? if <1.21.3 {
/*package net.mt1006.mocap.mixin;

//? if <1.20.4 {
/^import net.minecraft.world.phys.Vec3;
^///?}
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.mt1006.mocap.events.ExplosionEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;

import java.util.List;
import java.util.Map;

@Mixin(Explosion.class)
public abstract class ExplosionMixin
{
	@Shadow @Final private Level level;
	@Shadow @Final private ObjectArrayList<BlockPos> toBlow;
	//? if <1.20.4 {
	/^@Shadow @Final private double x;
	@Shadow @Final private double y;
	@Shadow @Final private double z;
	@Shadow @Final private float radius;
	^///?}
	@Unique private Map<BlockPos, BlockState> mocap_previousStates = Map.of();

	@Inject(method = "finalizeExplosion", at = @At("HEAD"))
	private void atFinalizeExplosion(boolean spawnParticles, CallbackInfo ci)
	{
		if (!(level instanceof ServerLevel serverLevel)) { return; }
		boolean destroysBlocks = ((Explosion)(Object)this).interactsWithBlocks();
		mocap_previousStates = ExplosionEvent.getStates(serverLevel, destroysBlocks ? toBlow : List.of());
	}

	@Inject(method = "finalizeExplosion", at = @At("RETURN"))
	private void atFinalizeExplosionEnd(boolean spawnParticles, CallbackInfo ci)
	{
		if (!(level instanceof ServerLevel serverLevel)) { return; }
		Explosion explosion = (Explosion)(Object)this;
		//? if >=1.20.4 && <1.21.3 {
		ExplosionEvent.onExplosion(serverLevel, explosion.getDirectSourceEntity(), explosion.center(), explosion.radius(), mocap_previousStates);
		//?} elif <1.20.4 {
		/^ExplosionEvent.onExplosion(serverLevel, explosion.getDirectSourceEntity(), new Vec3(x, y, z), radius, mocap_previousStates);
		^///?}
	}
}

*///?}