package net.vowless.mocapplayeranimator;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import org.jetbrains.annotations.Nullable;

/** The animations the recorded player plays at this moment, as written by the client part (see LocalAnimations). */
public class AnimationState implements MocapStateAction
{
	private final String animations;

	private AnimationState(String animations)
	{
		this.animations = animations;
	}

	public AnimationState(Reader reader)
	{
		animations = reader.readString();
	}

	public static @Nullable AnimationState fromEntity(Entity entity)
	{
		return entity instanceof ServerPlayer player ? new AnimationState(MocapPlayerAnimator.animationsOf(player)) : null;
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		return !animations.equals(((AnimationState)previousAction).animations);
	}

	@Override public boolean shouldBeInitialized()
	{
		return !animations.isEmpty();
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addString(animations);
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (!(ctx.getEntity() instanceof ServerPlayer actor)) { return Result.IGNORED; }
		MocapPlayerAnimator.setAnimations(actor, animations);
		return Result.OK;
	}
}
