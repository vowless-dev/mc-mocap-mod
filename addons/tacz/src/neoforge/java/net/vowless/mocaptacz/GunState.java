package net.vowless.mocaptacz;

import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.entity.ReloadState;
import com.tacz.guns.entity.sync.ModSyncedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import org.jetbrains.annotations.Nullable;

/** What other players see of the gun: aiming, reloading, bolting and lowering it while sprinting. */
public class GunState implements MocapStateAction
{
	private static final int AIMING = 1, BOLTING = 2;
	private final boolean aiming, bolting;
	private final float aimingProgress, sprintTime;
	private final ReloadState.StateType reloadType;

	private GunState(boolean aiming, boolean bolting, float aimingProgress, float sprintTime, ReloadState.StateType reloadType)
	{
		this.aiming = aiming;
		this.bolting = bolting;
		this.aimingProgress = aimingProgress;
		this.sprintTime = sprintTime;
		this.reloadType = reloadType;
	}

	public GunState(Reader reader)
	{
		int flags = reader.readByte();
		aiming = (flags & AIMING) != 0;
		bolting = (flags & BOLTING) != 0;
		aimingProgress = reader.readFloat();
		sprintTime = reader.readFloat();
		reloadType = ReloadState.StateType.values()[reader.readByte()];
	}

	public static @Nullable GunState fromEntity(Entity entity)
	{
		if (!(entity instanceof Player player)) { return null; }
		IGunOperator operator = IGunOperator.fromLivingEntity(player);
		return new GunState(operator.getSynIsAiming(), operator.getSynIsBolting(), operator.getSynAimingProgress(),
				operator.getSynSprintTime(), operator.getSynReloadState().getStateType());
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		GunState previous = (GunState)previousAction;
		return aiming != previous.aiming || bolting != previous.bolting || aimingProgress != previous.aimingProgress
				|| sprintTime != previous.sprintTime || reloadType != previous.reloadType;
	}

	@Override public boolean shouldBeInitialized()
	{
		return true;
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addByte((byte)((aiming ? AIMING : 0) | (bolting ? BOLTING : 0)));
		writer.addFloat(aimingProgress);
		writer.addFloat(sprintTime);
		writer.addByte((byte)reloadType.ordinal());
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (!(ctx.getEntity() instanceof LivingEntity actor)) { return Result.IGNORED; }
		GunPlayback.add(actor, ctx, () -> apply(actor));
		return Result.OK;
	}

	/** Actors don't tick like players, so TaCZ doesn't update these values for them. */
	private void apply(LivingEntity actor)
	{
		var data = IGunOperator.fromLivingEntity(actor).getDataHolder();
		data.isAiming = aiming;
		data.aimingProgress = aimingProgress; // for spread of bullets

		ReloadState reloadState = new ReloadState();
		reloadState.setStateType(reloadType);
		ModSyncedEntityData.IS_AIMING_KEY.setValue(actor, aiming);
		ModSyncedEntityData.IS_BOLTING_KEY.setValue(actor, bolting);
		ModSyncedEntityData.AIMING_PROGRESS_KEY.setValue(actor, aimingProgress);
		ModSyncedEntityData.SPRINT_TIME_KEY.setValue(actor, sprintTime);
		ModSyncedEntityData.RELOAD_STATE_KEY.setValue(actor, reloadState);
	}
}
