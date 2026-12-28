package net.mt1006.mocap.mixin.fields;

//? if >=1.20.6 {
import net.minecraft.core.particles.ParticleOptions;
//?}
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

//? if >=1.20.6 {
import java.util.List;
//?}

@Mixin(LivingEntity.class)
public interface LivingEntityFields
{
	@Accessor static @Nullable EntityDataAccessor<Byte> getDATA_LIVING_ENTITY_FLAGS() { return null; }
	//? if >=1.20.6 {
	@Accessor static @Nullable EntityDataAccessor<List<ParticleOptions>> getDATA_EFFECT_PARTICLES() { return null; }
	//?} elif <1.20.6 {
	/*@Accessor static @Nullable EntityDataAccessor<Integer> getDATA_EFFECT_COLOR_ID() { return null; }
	*///?}
	@Accessor static @Nullable EntityDataAccessor<Boolean> getDATA_EFFECT_AMBIENCE_ID() { return null; }
	//? if >=26.3 {
	@Accessor LivingEntity.SwingState getSwingState();
	//?}
	@Invoker void callDetectEquipmentUpdates();
}
