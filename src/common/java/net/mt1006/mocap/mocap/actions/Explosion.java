package net.mt1006.mocap.mocap.actions;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;

/** Only visual and sound effects, blocks destroyed by the explosion are recorded as separate actions. */
public class Explosion implements MocapAction
{
	private final Vec3 pos;
	private final float radius;

	public Explosion(Vec3 pos, float radius)
	{
		this.pos = pos;
		this.radius = radius;
	}

	public Explosion(Reader reader)
	{
		pos = reader.readVec3();
		radius = reader.readFloat();
	}

	@Override public void write(Writer writer, MocapRecordingData data)
	{
		writer.addVec3(pos);
		writer.addFloat(radius);
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		Vec3 finPos = ctx.getTransformer().transformPos(pos);
		ctx.getLevel().sendParticles(radius >= 2.0f ? ParticleTypes.EXPLOSION_EMITTER : ParticleTypes.EXPLOSION,
				//? if >=1.21.4 {
				true, true, finPos.x, finPos.y, finPos.z, 1, 0.0, 0.0, 0.0, 0.0);
		ctx.getLevel().playSound(null, finPos.x, finPos.y, finPos.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 4.0f, 0.7f);
				//?} elif <1.20.6 {
				/*finPos.x, finPos.y, finPos.z, 1, 0.0, 0.0, 0.0, 0.0);
		ctx.getLevel().playSound(null, finPos.x, finPos.y, finPos.z, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 4.0f, 0.7f);
				*///?} elif >=1.20.6 && <1.21.4 {
				/*finPos.x, finPos.y, finPos.z, 1, 0.0, 0.0, 0.0, 0.0);
		ctx.getLevel().playSound(null, finPos.x, finPos.y, finPos.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 4.0f, 0.7f);
				*///?}
		return Result.OK;
	}
}
