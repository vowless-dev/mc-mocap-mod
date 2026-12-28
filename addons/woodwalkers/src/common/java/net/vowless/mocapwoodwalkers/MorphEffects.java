package net.vowless.mocapwoodwalkers;

//? if >=1.21.8 {
import dev.tocraft.walkers.api.PlayerShape;
//?}
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.mt1006.mocap.api.v1.extension.MocapExtension;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import org.jetbrains.annotations.Nullable;
//? if <1.21.8 {
/*import tocraft.walkers.api.PlayerShape;
*///?}

import java.util.function.Supplier;

/** Records what Woodwalkers does for a morphed player: ambient sounds, and sounds and animations of abilities. */
public class MorphEffects
{
	private static final double MAX_DISTANCE_SQR = 4.0; // hurt mobs around also make sounds, but mocap records them
	private static @Nullable ServerPlayer source = null; // only used on the server thread

	public static void begin(Player player)
	{
		if (!(player instanceof ServerPlayer serverPlayer)) { return; }
		MocapExtension extension = MocapWoodwalkers.extension;
		boolean record = extension != null && extension.isRecordingActive() && PlayerShape.getCurrentShape(player) != null;
		source = record ? serverPlayer : null;
	}

	public static void end(Player player)
	{
		if (player instanceof ServerPlayer) { source = null; }
	}

	public static boolean isSource(Object entity)
	{
		return source != null && source == entity;
	}

	public static void add(Supplier<MocapAction> action)
	{
		if (source == null || MocapWoodwalkers.extension == null) { return; }
		MocapWoodwalkers.extension.findRecordingByRecordedPlayer(source).forEach((recording) -> recording.addAction(action.get()));
	}

	public static void addNear(Vec3 pos, Supplier<MocapAction> action)
	{
		if (source != null && source.position().distanceToSqr(pos) < MAX_DISTANCE_SQR) { add(action); }
	}
}
