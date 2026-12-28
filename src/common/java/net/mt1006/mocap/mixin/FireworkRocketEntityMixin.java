package net.mt1006.mocap.mixin;

import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.mt1006.mocap.MocapMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FireworkRocketEntity.class)
public class FireworkRocketEntityMixin {
	@Inject(method = "getItem", at = @At("HEAD"), cancellable = true)
	private void mocap_hideInvisibleFireworkItem(CallbackInfoReturnable<net.minecraft.world.item.ItemStack> cir) {
		if (((FireworkRocketEntity) (Object) this).isInvisible()) {
			cir.setReturnValue(net.minecraft.world.item.ItemStack.EMPTY);
		}
	}

	@Inject(method = "shouldRenderAtSqrDistance", at = @At("HEAD"), cancellable = true)
	private void mocap_hideInvisibleFireworkSqr(double distance, CallbackInfoReturnable<Boolean> cir) {
		if (((FireworkRocketEntity) (Object) this).isInvisible()) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
	private void mocap_hideInvisibleFirework(double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
		if (((FireworkRocketEntity) (Object) this).isInvisible()) {
			cir.setReturnValue(false);
		}
	}
}
