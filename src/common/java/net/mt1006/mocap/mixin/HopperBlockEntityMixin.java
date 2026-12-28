package net.mt1006.mocap.mixin;

import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.mt1006.mocap.mocap.playing.PlaybackManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HopperBlockEntity.class)
public class HopperBlockEntityMixin
{
	/** Hoppers ignore the pickup delay, so they would still duplicate items dropped in a playback. */
	@Inject(method = "addItem(Lnet/minecraft/world/Container;Lnet/minecraft/world/entity/item/ItemEntity;)Z", at = @At("HEAD"), cancellable = true)
	private static void beforeAddItem(Container container, ItemEntity item, CallbackInfoReturnable<Boolean> cir)
	{
		//? if >=26.1 {
		if (item.hasPickUpDelay() && item.entityTags().contains(PlaybackManager.MOCAP_ENTITY_TAG)) { cir.setReturnValue(false); }
		//?} elif <26.1 {
		/*if (item.hasPickUpDelay() && item.getTags().contains(PlaybackManager.MOCAP_ENTITY_TAG)) { cir.setReturnValue(false); }
		*///?}
	}
}
