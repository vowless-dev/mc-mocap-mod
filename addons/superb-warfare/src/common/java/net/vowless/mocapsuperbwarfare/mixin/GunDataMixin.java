package net.vowless.mocapsuperbwarfare.mixin;

import com.atsuishio.superbwarfare.data.gun.GunData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.vowless.mocapsuperbwarfare.GunAction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

/** Shots of players, as their clients asked for them. One shot can go through both methods, it's recorded once. */
@Mixin(value = GunData.class, remap = false)
public class GunDataMixin
{
	@Unique private static int mocap$depth = 0;

	@Inject(method = "shoot(Lnet/minecraft/world/entity/Entity;DZLjava/util/UUID;)V", at = @At("HEAD"))
	private void mocap$onShoot(Entity shooter, double spread, boolean zoom, UUID uuid, CallbackInfo ci)
	{
		if (mocap$depth++ == 0) { GunAction.recordShot(shooter, spread, zoom, null); }
	}

	@Inject(method = "shoot(Lnet/minecraft/world/entity/Entity;DZLjava/util/UUID;)V", at = @At("RETURN"))
	private void mocap$afterShoot(Entity shooter, double spread, boolean zoom, UUID uuid, CallbackInfo ci)
	{
		mocap$depth--;
	}

	@Inject(method = "shoot(Lnet/minecraft/world/entity/Entity;DZLjava/util/UUID;Lnet/minecraft/world/phys/Vec3;)V", at = @At("HEAD"))
	private void mocap$onShootAt(Entity shooter, double spread, boolean zoom, UUID uuid, Vec3 target, CallbackInfo ci)
	{
		if (mocap$depth++ == 0) { GunAction.recordShot(shooter, spread, zoom, target); }
	}

	@Inject(method = "shoot(Lnet/minecraft/world/entity/Entity;DZLjava/util/UUID;Lnet/minecraft/world/phys/Vec3;)V", at = @At("RETURN"))
	private void mocap$afterShootAt(Entity shooter, double spread, boolean zoom, UUID uuid, Vec3 target, CallbackInfo ci)
	{
		mocap$depth--;
	}
}
