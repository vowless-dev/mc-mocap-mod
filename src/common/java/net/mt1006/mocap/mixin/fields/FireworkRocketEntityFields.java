package net.mt1006.mocap.mixin.fields;

import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.item.ItemStack;

@Mixin(FireworkRocketEntity.class)
public interface FireworkRocketEntityFields
{
	@Invoker("isAttachedToEntity")
	boolean callIsAttachedToEntity();

	@Accessor("DATA_ID_FIREWORKS_ITEM")
	static EntityDataAccessor<ItemStack> getDATA_ID_FIREWORKS_ITEM() {
		throw new AssertionError();
	}
}
