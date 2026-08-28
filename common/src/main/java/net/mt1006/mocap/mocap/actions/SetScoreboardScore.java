package net.mt1006.mocap.mocap.actions;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;

public class SetScoreboardScore implements MocapAction
{
	private final String objective;
	private final int score;

	public SetScoreboardScore(String objective, int score)
	{
		this.objective = objective;
		this.score = score;
	}

	public SetScoreboardScore(Reader reader)
	{
		this.objective = reader.readString();
		this.score = reader.readInt();
	}

	@Override public void write(Writer writer, MocapRecordingData data)
	{
		writer.addString(objective);
		writer.addInt(score);
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		Entity entity = ctx.getEntity();
		if (entity == null) return Result.IGNORED;

		if (this.objective.equals("kills") && ctx.getModifiers().getKillsScore() != null) {
			return Result.IGNORED;
		}
		
		Scoreboard scoreboard = entity.level().getServer().getScoreboard();
		Objective obj = scoreboard.getObjective(this.objective);
		if (obj != null) {
			scoreboard.getOrCreatePlayerScore(entity, obj, true).set(this.score);
		}
		return Result.OK;
	}
}
