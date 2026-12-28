//? if >=26.3 {
package net.mt1006.mocap.mixin.fields;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.SwingState.class)
public interface SwingStateFields
{
	@Accessor int getTicks();
}

//?}