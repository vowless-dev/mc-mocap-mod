package net.mt1006.mocap.mocap.actions;

import net.mt1006.mocap.mocap.playing.HiddenEntities;
import net.mt1006.mocap.mocap.settings.Settings;
import net.mt1006.mocap.mocap.playing.playback.ActionContext;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.mt1006.mocap.api.v1.controller.config.MocapNbtRecordingMode;
import net.mt1006.mocap.api.v1.controller.config.MocapRecordingConfig;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.modifiers.MocapEntityFilter;
import net.mt1006.mocap.mocap.playing.PlaybackManager;
import net.mt1006.mocap.utils.Utils;
import org.jetbrains.annotations.Nullable;

public class EntityUpdate implements MocapAction
{
	private final UpdateType type;
	private final int id;
	private final @Nullable String nbtString;
	private final @Nullable Vec3 position;
	private static final String SOURCE_UUID_TAG = "MocapSourceUUID";

	public static EntityUpdate addEntity(int id, Entity entity, MocapRecordingConfig config)
	{
		String nbtString = serializeEntityNBT(entity, config).toString();
		return new EntityUpdate(UpdateType.ADD, id, nbtString, entity.position());
	}

	public static EntityUpdate removeEntity(int id)
	{
		return new EntityUpdate(UpdateType.REMOVE, id, null, null);
	}

	public static EntityUpdate kill(int id)
	{
		return new EntityUpdate(UpdateType.KILL, id, null, null);
	}

	public static EntityUpdate hurt(int id)
	{
		return new EntityUpdate(UpdateType.HURT, id, null, null);
	}

	public static EntityUpdate playerMount(int id)
	{
		return new EntityUpdate(UpdateType.PLAYER_MOUNT, id, null, null);
	}

	public static EntityUpdate playerDismount()
	{
		return new EntityUpdate(UpdateType.PLAYER_DISMOUNT, 0, null, null);
	}

	private EntityUpdate(UpdateType type, int id, @Nullable String nbtString, @Nullable Vec3 position)
	{
		this.type = type;
		this.id = id;
		this.nbtString = nbtString;
		this.position = position;
	}

	public EntityUpdate(Reader reader)
	{
		type = UpdateType.fromId(reader.readByte());
		id = reader.readInt();
		nbtString = type == UpdateType.ADD ? reader.readString() : null;
		position = type == UpdateType.ADD ? reader.readVec3() : null;
	}

	public int getId()
	{
		return id;
	}

	public boolean isHurt()
	{
		return type == UpdateType.HURT;
	}

	public boolean isRemoval()
	{
		return type == UpdateType.REMOVE || type == UpdateType.KILL;
	}

	public boolean isMount()
	{
		return type == UpdateType.PLAYER_MOUNT;
	}

	public boolean isDismount()
	{
		return type == UpdateType.PLAYER_DISMOUNT;
	}

	public static CompoundTag serializeEntityNBT(Entity entity, MocapRecordingConfig config)
	{
		CompoundTag nbt = new CompoundTag();

		// getEncodeId() can't be used, as it returns null for entities which normally aren't saved (e.g. fishing hooks)
		nbt.putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString());

		if (config.getNbtRecordingMode() != MocapNbtRecordingMode.DISABLED) { entity.saveWithoutId(nbt); }
		nbt.remove("UUID");
		nbt.remove("Pos");
		nbt.remove("Motion");

				if (config.getNbtRecordingMode() == MocapNbtRecordingMode.FILTERED) { filterEntityNBT(nbt, entity); }

		nbt.putString(SOURCE_UUID_TAG, entity.getStringUUID());

		if (entity instanceof net.minecraft.world.entity.projectile.FireworkRocketEntity) {
			if (((net.mt1006.mocap.mixin.fields.FireworkRocketEntityFields) entity).callIsAttachedToEntity()) {
				nbt.putBoolean("MocapAttachedFirework", true);
			}
		}

		return nbt;
	}

	public static void filterEntityNBT(CompoundTag nbt, Entity entity)
	{
		nbt.remove("Brain");
		nbt.remove("EggLayTime");
		nbt.remove("CanPickUpLoot");
		nbt.remove("NoAI");
		nbt.remove("ForcedAge");
		nbt.remove("EggLayTime");
		nbt.remove("fall_distance");
		if (nbt.getShort("HurtTime") == 0) { nbt.remove("HurtTime"); }
		if (nbt.getShort("DeathTime") == 0) { nbt.remove("DeathTime"); }
		if (nbt.getInt("HurtByTimestamp") == 0) { nbt.remove("HurtByTimestamp"); }
		if (nbt.getShort("Air") == entity.getMaxAirSupply()) { nbt.remove("Air"); }
		if (nbt.getFloat("AbsorptionAmount") == 0.0f) { nbt.remove("AbsorptionAmount"); }
		if (entity instanceof LivingEntity living && nbt.getFloat("Health") == living.getMaxHealth()) { nbt.remove("Health"); }

		if (nbt.getInt("Age") >= 0) { nbt.remove("Age"); }
		else { nbt.putInt("Age", -9); } // -9 is short in string form and is enough time for playback to set IS_BABY flag

		ListTag listTag;
		try { listTag = nbt.getList("attributes", Tag.TAG_COMPOUND); }
		catch (Exception e) { listTag = null; }
		if (listTag != null && !listTag.isEmpty())
		{
			ListTag newListTag = new ListTag();
			for (Tag tag : listTag)
			{
				CompoundTag attribute = (CompoundTag)tag;
				String attributeIdStr = attribute != null ? attribute.getString("id") : null;
				ResourceLocation attributeId = attributeIdStr != null ? ResourceLocation.tryParse(attributeIdStr) : null;

				if (attributeId == null)
				{
					// this means attribute list is broken, but keep it anyway
					newListTag.add(tag);
					continue;
				}

				if (Attributes.FOLLOW_RANGE.is(attributeId)) { continue; }
				if (Attributes.ATTACK_DAMAGE.is(attributeId)) { continue; }
				if (Attributes.FALL_DAMAGE_MULTIPLIER.is(attributeId)) { continue; }
				if (Attributes.SAFE_FALL_DISTANCE.is(attributeId)) { continue; }
				newListTag.add(tag);
			}

			if (newListTag.isEmpty()) { nbt.remove("attributes"); }
			else { nbt.put("attributes", newListTag); }
		}
	}

	@Override public void write(Writer writer, MocapRecordingData data)
	{
		writer.addByte(type.id);
		writer.addInt(id);

		if (type == UpdateType.ADD)
		{
			writer.addString(nbtString != null ? nbtString : "");
			writer.addVec3(position != null ? position : Vec3.ZERO);
		}
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		switch (type)
		{
			case ADD:
				return executeAdd(ctx);

			case PLAYER_DISMOUNT:
				ctx.getEntity().stopRiding();
				return Result.OK;

			case NONE:
				return Result.IGNORED;
		}

		MocapActionContext.EntityData entityData = ctx.getEntityData(id);
		if (entityData == null)
		{
			Entity sharedEntity = ctx instanceof ActionContext actionContext ? actionContext.getSharedEntity(id) : null;
			if (type != UpdateType.PLAYER_MOUNT || sharedEntity == null || sharedEntity.isRemoved()) { return Result.IGNORED; }

			ctx.getEntity().startRiding(sharedEntity, true);
			return Result.OK;
		}
		Entity entity = entityData.entity;

		switch (type)
		{
			case REMOVE:
				entity.remove(Entity.RemovalReason.KILLED);
				return Result.OK;

			case KILL:
				Utils.resetDamageCooldown(entity); // for sound effect
				entity.kill();
				return Result.OK;

			case HURT:
				Hurt.hurtEntity(entity, ctx.getConfig());
				return Result.OK;

			case PLAYER_MOUNT:
				ctx.getEntity().startRiding(entity, true);
				return Result.OK;
		}
		return Result.IGNORED;
	}

	private static void hideRealEntity(MocapActionContext ctx, String sourceUuid)
	{
		java.util.UUID uuid;
		try { uuid = java.util.UUID.fromString(sourceUuid); }
		catch (IllegalArgumentException e) { return; } // it's empty in older recordings

		Entity realEntity = ctx.getLevel().getEntity(uuid);
		if (realEntity != null && !(realEntity instanceof net.minecraft.world.entity.player.Player)) { HiddenEntities.hide(realEntity, ctx); }
	}

	private Result executeAdd(MocapActionContext ctx)
	{
		MocapEntityFilter filter = ctx.getEntityFilter();
		if (nbtString == null || position == null || ctx.hasEntity(id) || filter.isEmpty()) { return Result.IGNORED; }

		CompoundTag nbt;
		try
		{
			nbt = Utils.nbtFromString(nbtString);
		}
		catch (Exception e)
		{
			Utils.exception(e, "Exception occurred when parsing entity NBT data!");
			return Result.ERROR;
		}

		String sourceUuid = nbt.getString(SOURCE_UUID_TAG);
		if (ctx instanceof ActionContext actionContext && !sourceUuid.isEmpty() && Settings.DEDUPLICATE_ENTITIES.val
				&& actionContext.useSharedEntity(id, sourceUuid, position))
		{
			return Result.IGNORED;
		}

		if (Settings.HIDE_RECORDED_ENTITIES.val) { hideRealEntity(ctx, sourceUuid); }

		java.util.UUID uuid = ctx.getEntity().getUUID();
		int[] uuidArray = net.minecraft.core.UUIDUtil.uuidToIntArray(uuid);
		if (nbt.contains("Owner")) {
			nbt.putIntArray("Owner", uuidArray);
		}
		if (nbt.contains("owner")) {
			nbt.putIntArray("owner", uuidArray);
		}
		if (nbt.contains("Thrower")) {
			nbt.putIntArray("Thrower", uuidArray);
		}

		Entity entity = EntityType.create(nbt, ctx.getLevel()).orElse(null);
		if (entity == null || !filter.isAllowed(entity)) { return Result.IGNORED; }

				if (nbt.getBoolean("MocapAttachedFirework") || 
			(entity instanceof net.minecraft.world.entity.projectile.FireworkRocketEntity && ctx.getMainEntity() != null && ctx.getMainEntity() instanceof LivingEntity && ((LivingEntity)ctx.getMainEntity()).isFallFlying())) {
			
			// If it's a firework attached to a player, we must empty out its item data on the server.
			// This tells the vanilla client renderer not to draw the rocket model, while keeping the particle trail!
			if (entity instanceof net.minecraft.world.entity.projectile.FireworkRocketEntity) {
				entity.getEntityData().set(net.mt1006.mocap.mixin.fields.FireworkRocketEntityFields.getDATA_ID_FIREWORKS_ITEM(), net.minecraft.world.item.ItemStack.EMPTY);
			}
		}

		entity.setPos(ctx.getTransformer().transformPos(position));
		entity.setDeltaMovement(0.0, 0.0, 0.0);
		entity.setNoGravity(true);
		entity.setInvulnerable(ctx.getConfig().getInvulnerablePlayback());
		entity.addTag(PlaybackManager.MOCAP_ENTITY_TAG);
		if (entity instanceof Mob) { ((Mob)entity).setNoAi(true); }
		if (entity instanceof FishingHook hook && ctx.getMainEntity() instanceof Player) { hook.setOwner(ctx.getMainEntity()); }
		if (entity instanceof ItemEntity item && !Settings.CAN_PICK_UP_ITEMS.val) { item.setNeverPickUp(); }
		if (entity instanceof PrimedTnt tnt) { tnt.setFuse(tnt.getFuse() + 10000); } // explosion is recorded, so it can't really explode
		ctx.getModifiers().getTransformations().applyScaleToEntity(entity);

		ctx.getLevel().addFreshEntity(entity);
		ctx.addEntity(id, entity, position);
		if (ctx instanceof ActionContext actionContext && !sourceUuid.isEmpty()) { actionContext.shareEntity(entity, sourceUuid, position); }
		return Result.OK;
	}

	public enum UpdateType
	{
		NONE(0),
		ADD(1),
		REMOVE(2),
		KILL(3),
		HURT(4),
		PLAYER_MOUNT(5),
		PLAYER_DISMOUNT(6);

		private static final UpdateType[] VALUES = values();
		private final byte id;

		UpdateType(int id)
		{
			this.id = (byte)id;
		}

		private static UpdateType fromId(byte id)
		{
			for (UpdateType type : VALUES)
			{
				if (type.id == id) { return type; }
			}
			return NONE;
		}
	}
}
