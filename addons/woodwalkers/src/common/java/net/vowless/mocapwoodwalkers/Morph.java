package net.vowless.mocapwoodwalkers;

//? if >=26.2 {
import dev.tocraft.walkers.api.PlayerShape;
import net.minecraft.core.registries.BuiltInRegistries;
//?} elif >=1.21.8 && <26.2 {
/*import dev.tocraft.walkers.api.PlayerShape;
*///?}
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
//? if >=26.2 {
import net.minecraft.resources.Identifier;
//?}
import net.minecraft.server.level.ServerPlayer;
//? if >=1.21.8 {
import net.minecraft.util.ProblemReporter;
//?}
import net.minecraft.world.entity.Entity;
//? if >=1.21.3 {
import net.minecraft.world.entity.EntitySpawnReason;
//?}
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
//? if >=1.21.8 {
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
//?}
import net.minecraft.world.phys.Vec3;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import org.jetbrains.annotations.Nullable;
//? if <1.21.8 {
/*import tocraft.walkers.api.PlayerShape;
*///?}

import java.util.List;

/** The mob that a player is morphed into, with its NBT. The type is empty if the player isn't morphed. */
public class Morph implements MocapStateAction
{
	// These belong to the player and not to the look of the mob, many of them change every tick
	//? if >=26.3 {
	private static final List<String> IGNORED_TAGS = List.of("UUID", "Pos", "Motion", "Rotation", "fall_distance", "Fire", "Air",
			"OnGround", "PortalCooldown", "Invulnerable", "NoGravity", "FallFlying", "HurtTime", "invulnerable_time", "DeathTime",
			"ticks_since_last_hurt_by_mob", "last_hurt_by_player_memory_time", "current_impulse_context_reset_grace_time",
			"TicksFrozen", "Passengers", "Brain", "leash");
	//?} elif <1.20.6 {
	/*private static final List<String> IGNORED_TAGS = List.of("UUID", "Pos", "Motion", "Rotation", "FallDistance", "Fire", "Air",
			"OnGround", "PortalCooldown", "Invulnerable", "NoGravity", "FallFlying", "HurtTime", "HurtByTimestamp", "DeathTime",
			"TicksFrozen", "Passengers", "Brain", "Leash");
	*///?} elif >=1.20.6 && <1.21.5 {
	/*private static final List<String> IGNORED_TAGS = List.of("UUID", "Pos", "Motion", "Rotation", "FallDistance", "Fire", "Air",
			"OnGround", "PortalCooldown", "Invulnerable", "NoGravity", "FallFlying", "HurtTime", "HurtByTimestamp", "DeathTime",
			"TicksFrozen", "Passengers", "Brain", "leash");
	*///?} elif >=1.21.5 && <26.1 {
	/*private static final List<String> IGNORED_TAGS = List.of("UUID", "Pos", "Motion", "Rotation", "fall_distance", "Fire", "Air",
			"OnGround", "PortalCooldown", "Invulnerable", "NoGravity", "FallFlying", "HurtTime", "HurtByTimestamp", "DeathTime",
			"ticks_since_last_hurt_by_mob", "last_hurt_by_player_memory_time", "TicksFrozen", "Passengers", "Brain", "leash");
	*///?} elif =26.1 {
	/*private static final List<String> IGNORED_TAGS = List.of("UUID", "Pos", "Motion", "Rotation", "fall_distance", "Fire", "Air",
			"OnGround", "PortalCooldown", "Invulnerable", "NoGravity", "FallFlying", "HurtTime", "HurtByTimestamp", "DeathTime",
			"ticks_since_last_hurt_by_mob", "last_hurt_by_player_memory_time", "current_impulse_context_reset_grace_time",
			"TicksFrozen", "Passengers", "Brain", "leash");
	*///?} elif =26.2 {
	/*private static final List<String> IGNORED_TAGS = List.of("UUID", "Pos", "Motion", "Rotation", "fall_distance", "Fire", "Air",
			"OnGround", "PortalCooldown", "Invulnerable", "NoGravity", "FallFlying", "HurtTime", "DeathTime",
			"ticks_since_last_hurt_by_mob", "last_hurt_by_player_memory_time", "current_impulse_context_reset_grace_time",
			"TicksFrozen", "Passengers", "Brain", "leash");
	*///?}

	private final String type;
	private final String nbt;

	private Morph(String type, String nbt)
	{
		this.type = type;
		this.nbt = nbt;
	}

	public Morph(Reader reader)
	{
		type = reader.readString();
		nbt = reader.readString();
	}

	public static @Nullable Morph fromEntity(Entity entity)
	{
		if (!(entity instanceof ServerPlayer player)) { return null; }
		LivingEntity shape = PlayerShape.getCurrentShape(player);
		if (shape == null) { return new Morph("", ""); }

		//? if >=1.21.8 {
		TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, player.registryAccess());
		shape.saveWithoutId(output);
		CompoundTag tag = output.buildResult();
		//?} elif <1.21.8 {
		/*CompoundTag tag = shape.saveWithoutId(new CompoundTag());
		*///?}
		IGNORED_TAGS.forEach(tag::remove);
		return new Morph(EntityType.getKey(shape.getType()).toString(), tag.toString());
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		Morph previous = (Morph)previousAction;
		return !type.equals(previous.type) || !nbt.equals(previous.nbt);
	}

	@Override public void write(Writer writer, MocapRecordingData data)
	{
		writer.addString(type);
		writer.addString(nbt);
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (!(ctx.getEntity() instanceof ServerPlayer actor)) { return Result.IGNORED; }
		LivingEntity oldShape = PlayerShape.getCurrentShape(actor);
		if (type.isEmpty() && oldShape == null) { return Result.IGNORED; }

		// Woodwalkers moves the player when the size changes
		Vec3 pos = actor.position();
		boolean noPhysics = actor.noPhysics;
		actor.noPhysics = true;

		try
		{
			if (!apply(actor, oldShape)) { return Result.IGNORED; }
		}
		catch (Exception e)
		{
			MocapWoodwalkers.LOGGER.warn("Failed to morph an actor into \"{}\"", type, e);
			return Result.IGNORED;
		}
		finally
		{
			actor.noPhysics = noPhysics;
			actor.setPos(pos);
		}

		ActorMorphs.refreshOnClients(actor);
		return Result.OK;
	}

	private boolean apply(ServerPlayer actor, @Nullable LivingEntity oldShape) throws Exception
	{
		if (type.isEmpty()) { return PlayerShape.updateShapes(actor, null); }

		//? if >=1.21.8 {
		ValueInput tag = TagValueInput.create(ProblemReporter.DISCARDING, actor.registryAccess(), TagParser.parseCompoundFully(nbt));
		//?} elif <1.21.5 {
		/*CompoundTag tag = TagParser.parseTag(nbt);
		*///?} elif =1.21.5 {
		/*CompoundTag tag = TagParser.parseCompoundFully(nbt);
		*///?}
		if (oldShape != null && EntityType.getKey(oldShape.getType()).toString().equals(type))
		{
			// updateShapes would also change health and dismount the actor
			oldShape.load(tag);
			ActorMorphs.updateShape(actor, oldShape);
			actor.refreshDimensions();
			//? if >=1.21.8 {
			actor.level().players().forEach((player) -> PlayerShape.sync(actor, player));
			//?} elif <1.21.8 {
			/*actor.serverLevel().players().forEach((player) -> PlayerShape.sync(actor, player));
			*///?}
			return true;
		}

		//? if >=26.2 {
		Identifier id = Identifier.tryParse(type);
		EntityType<?> entityType = id != null ? BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null) : null;
		if (entityType == null || !(entityType.create(actor.level(), EntitySpawnReason.COMMAND) instanceof LivingEntity shape))
		//?} elif <1.21.3 {
		/*EntityType<?> entityType = EntityType.byString(type).orElse(null);
		if (entityType == null || !(entityType.create(actor.level()) instanceof LivingEntity shape))
		*///?} elif >=1.21.3 && <26.2 {
		/*EntityType<?> entityType = EntityType.byString(type).orElse(null);
		if (entityType == null || !(entityType.create(actor.level(), EntitySpawnReason.COMMAND) instanceof LivingEntity shape))
		*///?}
		{
			MocapWoodwalkers.LOGGER.warn("Unknown mob \"{}\", the mod that adds it may be missing", type);
			return false;
		}

		shape.load(tag);
		ActorMorphs.updateShape(actor, shape);
		return PlayerShape.updateShapes(actor, shape);
	}
}
