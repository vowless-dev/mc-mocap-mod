package net.vowless.mocapsuperbwarfare;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import org.jetbrains.annotations.Nullable;

/** A shot, fired again by the actor with the gun in its hand. Reloads are in the data of the gun, which mocap records with the item. */
public class GunAction implements MocapAction
{
	private final double spread;
	private final boolean zoom;
	private final @Nullable Vec3 target;

	private GunAction(double spread, boolean zoom, @Nullable Vec3 target)
	{
		this.spread = spread;
		this.zoom = zoom;
		this.target = target;
	}

	public GunAction(Reader reader)
	{
		spread = reader.readDouble();
		zoom = reader.readBoolean();
		target = reader.readBoolean() ? new Vec3(reader.readDouble(), reader.readDouble(), reader.readDouble()) : null;
	}

	public static void recordShot(Entity shooter, double spread, boolean zoom, @Nullable Vec3 target)
	{
		if (GunPlayback.replaying || !(shooter instanceof Player player) || shooter.level().isClientSide()) { return; }
		if (MocapSuperbWarfare.extension == null || !MocapSuperbWarfare.extension.isRecordingActive()) { return; }
		MocapSuperbWarfare.extension.findRecordingByRecordedPlayer(player).forEach((recording) -> recording.addAction(new GunAction(spread, zoom, target)));
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addDouble(spread);
		writer.addBoolean(zoom);
		writer.addBoolean(target != null);
		if (target != null)
		{
			writer.addDouble(target.x);
			writer.addDouble(target.y);
			writer.addDouble(target.z);
		}
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (!(ctx.getEntity() instanceof LivingEntity actor)) { return Result.IGNORED; }
		GunPlayback.addActor(actor, ctx);
		return GunPlayback.shoot(actor, spread, zoom, target != null ? ctx.getTransformer().transformPos(target) : null);
	}

}
