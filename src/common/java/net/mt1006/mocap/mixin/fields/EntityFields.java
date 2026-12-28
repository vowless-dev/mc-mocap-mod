package net.mt1006.mocap.mixin.fields;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Entity.class)
public interface EntityFields
{
	@Accessor static @Nullable EntityDataAccessor<Byte> getDATA_SHARED_FLAGS_ID() { return null; }
	//? if <1.21.3 {
	/*@Invoker void callCheckInsideBlocks();
	*///?}
	@Invoker void callUnsetRemoved();
	@Invoker void callPlayStepSound(BlockPos pos, BlockState state);
}
