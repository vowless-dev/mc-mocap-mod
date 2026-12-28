package net.mt1006.mocap.mocap.playing.modifiers;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
//? if >=1.21.3 {
import net.minecraft.core.Holder;
//?}
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
import net.minecraft.util.ProblemReporter;
//?} elif <1.21.8 {
/*import net.minecraft.resources.ResourceLocation;
*///?} elif >=1.21.8 && <1.21.11 {
/*import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ProblemReporter;
*///?}
import net.minecraft.world.entity.Entity;
//? if >=1.21.3 {
import net.minecraft.world.entity.EntitySpawnReason;
//?}
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
//? if >=1.21.8 {
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;
//?}
import net.mt1006.mocap.api.v1.modifiers.MocapPlayerAsEntity;
import net.mt1006.mocap.mocap.files.SceneFiles;
import net.mt1006.mocap.utils.Utils;
import org.jetbrains.annotations.Nullable;

public class PlayerAsEntity implements MocapPlayerAsEntity
{
	public static final PlayerAsEntity DISABLED = new PlayerAsEntity(null, null);
	private final @Nullable String entityId;
	private final @Nullable String entityNbt;
	private final @Nullable EntityType<?> entityType;
	private final @Nullable CompoundTag compoundTag;

	public PlayerAsEntity(@Nullable String entityId, @Nullable String entityNbt)
	{
		this.entityId = entityId;
		this.entityNbt = entityNbt;
		this.entityType = prepareEntityType(entityId);
		this.compoundTag = prepareCompoundTag(entityNbt);
	}

	public static PlayerAsEntity fromObject(@Nullable SceneFiles.Reader reader)
	{
		return reader != null ? new PlayerAsEntity(reader.readString("id"), reader.readString("nbt")) : DISABLED;
	}

	@Override public boolean isEnabled()
	{
		return entityId != null;
	}

	//? if >=1.21.11 {
	@Override public @Nullable Identifier getEntityId()
	//?} elif <1.21.11 {
	/*@Override public @Nullable ResourceLocation getEntityId()
	*///?}
	{
		//? if >=1.21.11 {
		return entityId != null ? Identifier.tryParse(entityId) : null;
		//?} elif <1.21.11 {
		/*return entityId != null ? ResourceLocation.tryParse(entityId) : null;
		*///?}
	}

	@Override public @Nullable EntityType<?> getEntityType()
	{
		//? if >=1.21.11 {
		Identifier id = getEntityId();
		//?} elif <1.21.11 {
		/*ResourceLocation id = getEntityId();
		*///?}
		if (id == null || !BuiltInRegistries.ENTITY_TYPE.containsKey(id)) { return null; }
		//? if >=1.21.3 {
		Holder.Reference<EntityType<?>> entityTypeRef = BuiltInRegistries.ENTITY_TYPE.get(id).orElse(null);
		return entityTypeRef != null ? entityTypeRef.value() : null;
		//?} elif <1.21.3 {
		/*EntityType<?> entityTypeRef = BuiltInRegistries.ENTITY_TYPE.get(id);
		return BuiltInRegistries.ENTITY_TYPE.containsKey(id) ? entityTypeRef : null;
		*///?}
	}

	@Override public @Nullable String getRawEntityId()
	{
		return entityId;
	}

	@Override public @Nullable String getNbt()
	{
		return entityNbt;
	}

	@Override public @Nullable SceneFiles.Writer save()
	{
		if (!isEnabled()) { return null; }

		SceneFiles.Writer writer = new SceneFiles.Writer();
		writer.addString("id", entityId);
		writer.addString("nbt", entityNbt);

		return writer;
	}

	@Override public @Nullable Entity createEntity(Level level)
	{
		//? if >=1.21.8 {
		if (entityType == null) { return null; }
		//?} elif <1.21.3 {
		/*if (entityType == null && compoundTag == null) { return null; }
		if (entityType == null) { return EntityType.create(compoundTag, level).orElse(null); }
		*///?} elif >=1.21.3 && <1.21.8 {
		/*if (entityType == null && compoundTag == null) { return null; }
		if (entityType == null) { return EntityType.create(compoundTag, level, EntitySpawnReason.COMMAND).orElse(null); }
		*///?}

		//? if >=1.21.8 {
		ValueInput nbt = compoundTag != null
				? TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), compoundTag)
				: null;

		Entity entity = entityType.create(level, EntitySpawnReason.COMMAND);
		if (entity != null && nbt != null) { entity.load(nbt); }
		//?} elif <1.21.3 {
		/*// NBT usually doesn't contain entity id
		Entity entity = entityType.create(level);
		if (entity != null && compoundTag != null) { entity.load(compoundTag); }
		*///?} elif >=1.21.3 && <1.21.8 {
		/*// NBT usually doesn't contain entity id
		Entity entity = entityType.create(level, EntitySpawnReason.COMMAND);
		if (entity != null && compoundTag != null) { entity.load(compoundTag); }
		*///?}
		return entity;
	}

	//? if >=1.21.11 {
	private static @Nullable EntityType<?> prepareEntityType(@Nullable String idStr)
	//?} elif <1.21.11 {
	/*private static @Nullable EntityType<?> prepareEntityType(@Nullable String entityId)
	*///?}
	{
		//? if >=1.21.11 {
		if (idStr == null) { return null; }
		//?} elif <1.21.11 {
		/*if (entityId == null) { return null; }
		*///?}

		//? if >=1.21.11 {
		Identifier id = Identifier.parse(idStr);
		Holder.Reference<EntityType<?>> entityTypeRef = BuiltInRegistries.ENTITY_TYPE.get(id).orElse(null);
		return entityTypeRef != null ? entityTypeRef.value() : null;
		//?} elif <1.21.1 {
		/*ResourceLocation entityRes = new ResourceLocation(entityId);
		EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.get(entityRes);
		return BuiltInRegistries.ENTITY_TYPE.containsKey(entityRes) ? entityType : null;
		*///?} elif =1.21.1 {
		/*ResourceLocation entityRes = ResourceLocation.parse(entityId);
		EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.get(entityRes);
		return BuiltInRegistries.ENTITY_TYPE.containsKey(entityRes) ? entityType : null;
		*///?} elif >=1.21.3 && <1.21.11 {
		/*ResourceLocation entityRes = ResourceLocation.parse(entityId);
		Holder.Reference<EntityType<?>> entityTypeRef = BuiltInRegistries.ENTITY_TYPE.get(entityRes).orElse(null);
		return entityTypeRef != null ? entityTypeRef.value() : null;
		*///?}
	}

	private static @Nullable CompoundTag prepareCompoundTag(@Nullable String entityNbt)
	{
		try
		{
			return entityNbt != null ? Utils.nbtFromString(entityNbt) : null;
		}
		catch (CommandSyntaxException e) { return null; }
	}
}
