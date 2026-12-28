package net.mt1006.mocap.mixin;

//? if >=26.2 {
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
//?} elif <26.2 {
/*import net.minecraft.world.entity.monster.Slime;
*///?}
import net.mt1006.mocap.mocap.playing.PlaybackManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

//? if >=26.2 {
@Mixin(AbstractCubeMob.class)
//?} elif <26.2 {
/*@Mixin(Slime.class)
*///?}
public class SlimeMixin
{
	//? if >=26.2 {
	@Redirect(method = "remove", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/cubemob/AbstractCubeMob;isDeadOrDying()Z"))
	private boolean atRemove(AbstractCubeMob entity)
	//?} elif <26.2 {
	/*@Redirect(method = "remove", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/Slime;isDeadOrDying()Z"))
	private boolean atRemove(Slime entity)
	*///?}
	{
		// fix slime splitting
		// (this might be called after playback is finished,
		// so we shouldn't optimize it by checking if any is active)

		boolean val = entity.isDeadOrDying();
		//? if >=26.1 {
		return val && !entity.entityTags().contains(PlaybackManager.MOCAP_ENTITY_TAG);
		//?} elif <26.1 {
		/*return val && !entity.getTags().contains(PlaybackManager.MOCAP_ENTITY_TAG);
		*///?}
	}
}
