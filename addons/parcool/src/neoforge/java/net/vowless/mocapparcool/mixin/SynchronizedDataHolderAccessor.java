//? if <1.21.3 {
/*package net.vowless.mocapparcool.mixin;

import com.alrex.parcool.api.action.SynchronizedDataHolder;
import com.alrex.parcool.api.action.SynchronizedProperty;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = SynchronizedDataHolder.class, remap = false)
public interface SynchronizedDataHolderAccessor
{
	@Accessor("data") SynchronizedProperty<?>[] mocap_parcool$getProperties();
}

*///?}