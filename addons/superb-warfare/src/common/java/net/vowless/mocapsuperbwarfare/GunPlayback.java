package net.vowless.mocapsuperbwarfare;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.mt1006.mocap.api.v1.extension.MocapSetting;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

/** Guns of actors: they fire through Superb Warfare like players do. */
public class GunPlayback
{
	static @Nullable MocapSetting<Boolean> bulletsHurt = null;
	static boolean replaying = false; // shots of actors aren't recorded again
	private static final Map<LivingEntity, MocapActionContext> actors = new WeakHashMap<>();

	static void addActor(LivingEntity actor, MocapActionContext ctx)
	{
		actors.put(actor, ctx);
	}

	public static boolean isActor(@Nullable Entity entity)
	{
		return entity instanceof LivingEntity living && actors.containsKey(living);
	}

	public static boolean canHurt(@Nullable Entity attacker)
	{
		MocapActionContext ctx = attacker instanceof LivingEntity living ? actors.get(living) : null;
		return ctx == null || bulletsHurt == null || bulletsHurt.get(ctx);
	}

	static MocapAction.Result shoot(LivingEntity actor, double spread, boolean zoom, @Nullable Vec3 target)
	{
		GunData data = gun(actor);
		if (data == null) { return MocapAction.Result.IGNORED; }

		// the shot was possible while recording; the recorded gun already has one bullet less
		if (data.ammo.get() < 1) { data.ammo.set(1); }
		replaying = true;
		try
		{
			if (target != null) { data.shoot(actor, spread, zoom, null, target); }
			else { data.shoot(actor, spread, zoom, null); }
		}
		finally { replaying = false; }
		return MocapAction.Result.OK;
	}

	private static @Nullable GunData gun(LivingEntity actor)
	{
		ItemStack stack = actor.getMainHandItem();
		return !actor.isRemoved() && stack.getItem() instanceof GunItem ? GunData.from(stack) : null;
	}

	public static void onServerStop()
	{
		actors.clear();
	}
}
