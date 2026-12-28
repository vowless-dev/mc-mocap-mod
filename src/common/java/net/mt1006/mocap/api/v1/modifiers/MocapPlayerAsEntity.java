package net.mt1006.mocap.api.v1.modifiers;

import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} elif <1.21.11 {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.mt1006.mocap.mocap.files.SceneFiles;
import net.mt1006.mocap.mocap.playing.modifiers.PlayerAsEntity;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

public interface MocapPlayerAsEntity
{
	MocapPlayerAsEntity DISABLED = new PlayerAsEntity(null, null);

	static MocapPlayerAsEntity create(EntityType<?> entityType, @Nullable String nbt)
	{
		return create(BuiltInRegistries.ENTITY_TYPE.getKey(entityType), nbt);
	}

	//? if >=1.21.11 {
	static MocapPlayerAsEntity create(Identifier id, @Nullable String nbt)
	//?} elif <1.21.11 {
	/*static MocapPlayerAsEntity create(ResourceLocation id, @Nullable String nbt)
	*///?}
	{
		return new PlayerAsEntity(id.toString(), nbt);
	}

	boolean isEnabled();

	//? if >=1.21.11 {
	@Nullable Identifier getEntityId();
	//?} elif <1.21.11 {
	/*@Nullable ResourceLocation getEntityId();
	*///?}

	@Nullable EntityType<?> getEntityType();

	@Nullable String getRawEntityId();

	@Nullable String getNbt();

	@ApiStatus.Internal
	@Nullable SceneFiles.Writer save();

	@ApiStatus.Internal
	@Nullable Entity createEntity(Level level);
}
