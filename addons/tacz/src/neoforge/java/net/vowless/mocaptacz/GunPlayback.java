package net.vowless.mocaptacz;

import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.entity.ReloadState;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.gun.AbstractGunItem;
import com.tacz.guns.api.item.gun.FireMode;
import com.tacz.guns.entity.shooter.ShooterDataHolder;
import com.tacz.guns.network.NetworkHandler;
import com.tacz.guns.network.message.event.ServerMessageGunReload;
import com.tacz.guns.util.time.GunTime;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.mt1006.mocap.api.v1.extension.MocapSetting;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Uses guns with actors in the same way as TaCZ does it for players. */
public class GunPlayback
{
	private static final long LONG_AGO = 60000;
	static MocapSetting<Boolean> bulletsHurt;
	private static final Map<LivingEntity, MocapActionContext> actors = new HashMap<>();
	private static final List<Runnable> actions = new ArrayList<>();

	/** Actions wait for the end of the tick, when the actor already has the recorded item and position. */
	static void add(LivingEntity actor, MocapActionContext ctx, Runnable action)
	{
		if (actors.put(actor, ctx) == null) { actions.add(() -> draw(actor)); }
		actions.add(action);
	}

	/** Has to be called after mocap moved its actors. */
	static void onEndTick()
	{
		if (actors.isEmpty()) { return; }
		List<Runnable> currentActions = List.copyOf(actions);
		actions.clear();
		currentActions.forEach(Runnable::run);
		actors.keySet().forEach(GunPlayback::tickMelee);
		actors.keySet().removeIf((actor) -> actor.isRemoved() && actor.level().getGameTime() - removedAt(actor) > 200);
	}

	static void onServerStop()
	{
		actors.clear();
		actions.clear();
		removed.clear();
	}

	// bullets can still fly after the end of the playback
	private static final Map<LivingEntity, Long> removed = new java.util.WeakHashMap<>();

	private static long removedAt(LivingEntity actor)
	{
		return removed.computeIfAbsent(actor, (a) -> a.level().getGameTime());
	}

	static boolean isActor(@Nullable Entity entity)
	{
		return entity instanceof LivingEntity livingEntity && actors.containsKey(livingEntity);
	}

	static boolean canHurt(@Nullable LivingEntity attacker)
	{
		MocapActionContext ctx = attacker != null ? actors.get(attacker) : null;
		return ctx == null || bulletsHurt.get(ctx);
	}

	static void draw(LivingEntity actor)
	{
		if (!actor.isRemoved()) { IGunOperator.fromLivingEntity(actor).draw(actor::getMainHandItem); }
	}

	static void shoot(LivingEntity actor, float rotX, float rotY, float charge)
	{
		ItemStack recordedItem = actor.getMainHandItem(), gunItem = recordedItem.copy();
		IGun gun = IGun.getIGunOrNull(gunItem);
		if (gun == null || actor.isRemoved()) { return; }

		// The shot was possible while recording. The recorded item already has less ammo, so it's fired with a loaded copy.
		gun.setCurrentAmmoCount(gunItem, Math.max(gun.getCurrentAmmoCount(gunItem), 1));
		gun.setBulletInBarrel(gunItem, true);
		gun.setOverheatLocked(gunItem, false);
		gun.setFireMode(gunItem, FireMode.SEMI); // every bullet of a burst is recorded separately

		IGunOperator operator = IGunOperator.fromLivingEntity(actor);
		ShooterDataHolder data = operator.getDataHolder();
		long now = GunTime.nowMillis(), timestamp = now - data.baseTimestamp;
		data.setCurrentGunItem(() -> gunItem);
		data.shootTimestamp = timestamp - LONG_AGO;
		data.drawTimestamp = now - LONG_AGO;
		data.reloadStateType = ReloadState.StateType.NOT_RELOADING;
		data.isBolting = false;
		data.sprintTimeS = 0.0f;

		// TaCZ checks if exactly this item is held
		setMainHandItem(actor, gunItem);
		operator.shoot(() -> rotX, () -> rotY, timestamp, charge);
		setMainHandItem(actor, recordedItem);
		data.setCurrentGunItem(actor::getMainHandItem);
	}

	/** Without the sound of equipping it. */
	private static void setMainHandItem(LivingEntity actor, ItemStack item)
	{
		if (actor instanceof Player player) { player.getInventory().setItem(player.getInventory().selected, item); }
		else { actor.setItemInHand(InteractionHand.MAIN_HAND, item); }
	}

	/** Only shows it, ammo changes with the recorded item. */
	static void reload(LivingEntity actor)
	{
		if (!actor.isRemoved()) { NetworkHandler.sendToTrackingEntity(new ServerMessageGunReload(actor.getId(), actor.getMainHandItem()), actor); }
	}

	static void melee(LivingEntity actor)
	{
		if (actor.isRemoved()) { return; }
		IGunOperator operator = IGunOperator.fromLivingEntity(actor);
		ShooterDataHolder data = operator.getDataHolder();
		data.drawTimestamp = GunTime.nowMillis() - LONG_AGO;
		data.meleeTimestamp = -1;
		data.isBolting = false;
		operator.melee();
	}

	/** The hit comes a bit later than the start of the animation. */
	private static void tickMelee(LivingEntity actor)
	{
		ShooterDataHolder data = IGunOperator.fromLivingEntity(actor).getDataHolder();
		if (actor.isRemoved() || data.meleePrepTickCount < 0) { return; }
		if (data.meleePrepTickCount-- > 0) { return; }

		ItemStack gunItem = actor.getMainHandItem();
		if (gunItem.getItem() instanceof AbstractGunItem gun) { gun.melee(data, actor, gunItem); }
	}
}
