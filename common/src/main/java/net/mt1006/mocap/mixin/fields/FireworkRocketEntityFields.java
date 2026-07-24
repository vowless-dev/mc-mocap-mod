package net.mt1006.mocap.mixin.fields;

import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(FireworkRocketEntity.class)
public interface FireworkRocketEntityFields
{
	@Invoker("isAttachedToEntity")
	boolean callIsAttachedToEntity();
}
