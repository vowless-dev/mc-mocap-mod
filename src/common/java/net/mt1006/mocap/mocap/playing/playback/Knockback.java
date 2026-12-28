package net.mt1006.mocap.mocap.playing.playback;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.mt1006.mocap.mocap.settings.Settings;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Knockback of an actor (main entity of a recording playback).
 * Actor follows recorded positions, so knockback is an offset from them. After actor lands,
 * offset is gradually reduced, so it returns to its recorded path instead of staying shifted.
 */
public class Knockback
{
	//? if <26.2 {
	/*private @Nullable DamageSource damageSource = null;
	*///?}
	private static final Map<Entity, Knockback> actors = new WeakHashMap<>();
	private static final int MAX_FLIGHT_TICKS = 60;
	private static final double RETURN_FACTOR = 0.8;

	private Vec3 offset = Vec3.ZERO;
	private Vec3 velocity = Vec3.ZERO;
	private int flightTicks = 0;

	public static Knockback register(Entity actor)
	{
		Knockback knockback = new Knockback();
		actors.put(actor, knockback);
		return knockback;
	}

	public static void unregister(Entity actor)
	{
		actors.remove(actor);
	}

	//? if <1.21.5 {
	/*/^* Source of damage isn't passed when applying knockback, so it has to be saved earlier. ^/
	public static void onHurt(LivingEntity entity, DamageSource source)
	{
		Knockback knockback = actors.get(entity);
		if (knockback != null) { knockback.damageSource = source; }
	}

	*///?}
	/** Returns true if entity is an actor, which means that vanilla knockback has to be cancelled. */
	//? if >=26.2 {
	public static boolean onKnockback(LivingEntity entity, double power, double dirX, double dirZ, @Nullable DamageSource source)
	//?} elif <1.21.5 {
	/*public static boolean onKnockback(LivingEntity entity, double power, double dirX, double dirZ)
	*///?} elif >=1.21.5 && <26.2 {
	/*/^* Source of damage isn't passed when applying knockback, so it has to be saved earlier. ^/
	public static void onHurt(LivingEntity entity, DamageSource source)
	{
		Knockback knockback = actors.get(entity);
		if (knockback != null) { knockback.damageSource = source; }
	}

	public static boolean onKnockback(LivingEntity entity, double power, double dirX, double dirZ)
	*///?}
	{
		Knockback knockback = actors.get(entity);
		if (knockback == null) { return false; }
		//? if <26.2 {
		/*DamageSource source = knockback.damageSource;
		*///?}

		// recorded damage doesn't have a source position, and it shouldn't move an actor (it's already recorded)
		if (!Settings.KNOCKBACK.val || source == null || source.getSourcePosition() == null) { return true; }

		power *= 1.0 - entity.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
		Vec3 dir = new Vec3(dirX, 0.0, dirZ);
		if (power <= 0.0 || dir.lengthSqr() < 1.0e-5) { return true; }

		knockback.add(dir.normalize().scale(power), power, entity.onGround());
		return true;
	}

	private void add(Vec3 dir, double power, boolean onGround)
	{
		velocity = new Vec3(velocity.x / 2.0 - dir.x,
				onGround ? Math.min(0.4, velocity.y / 2.0 + power) : velocity.y,
				velocity.z / 2.0 - dir.z);
		flightTicks = 0;
	}

	public Vec3 getOffset()
	{
		return offset;
	}

	public boolean isFlying()
	{
		return velocity != Vec3.ZERO;
	}

	public void reset()
	{
		offset = Vec3.ZERO;
		velocity = Vec3.ZERO;
		flightTicks = 0;
	}

	/** Returns true if entity was moved. */
	public boolean tick(Entity entity, Vec3 recordedPos)
	{
		if (velocity == Vec3.ZERO)
		{
			if (offset == Vec3.ZERO) { return false; }

			offset = offset.scale(RETURN_FACTOR);
			if (offset.lengthSqr() < 0.0004) { offset = Vec3.ZERO; }
			entity.setPos(recordedPos.add(offset));
			return true;
		}

		entity.setPos(recordedPos.add(offset));
		entity.move(MoverType.SELF, velocity);
		entity.resetFallDistance();
		offset = entity.position().subtract(recordedPos);

		boolean onGround = entity.onGround();
		double friction = onGround ? 0.546 : 0.91;
		velocity = new Vec3(velocity.x * friction, onGround ? 0.0 : (velocity.y - 0.08) * 0.98, velocity.z * friction);

		boolean landed = onGround && velocity.horizontalDistanceSqr() < 0.0004;
		if (landed || ++flightTicks > MAX_FLIGHT_TICKS || entity.isPassenger())
		{
			velocity = Vec3.ZERO;
			flightTicks = 0;
		}
		return true;
	}

	/** With "player_physics" enabled actor isn't bound to its recorded position, so it's only pushed. */
	public boolean tickWithPhysics(Entity entity)
	{
		if (velocity == Vec3.ZERO) { return false; }

		entity.move(MoverType.SELF, velocity);
		velocity = new Vec3(velocity.x * 0.7, entity.onGround() ? 0.0 : (velocity.y - 0.08) * 0.98, velocity.z * 0.7);
		if (velocity.horizontalDistanceSqr() < 0.0004) { velocity = Vec3.ZERO; }
		return true;
	}
}
