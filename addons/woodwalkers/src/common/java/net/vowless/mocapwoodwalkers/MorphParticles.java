package net.vowless.mocapwoodwalkers;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//?} elif <26.1 {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.world.phys.Vec3;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;

/** Particles of an ability, only types without additional data. */
public class MorphParticles implements MocapAction
{
	private final String type;
	private final Vec3 pos;
	private final int count;
	private final Vec3 spread;
	private final double speed;

	public MorphParticles(SimpleParticleType type, Vec3 pos, int count, Vec3 spread, double speed)
	{
		this.type = String.valueOf(BuiltInRegistries.PARTICLE_TYPE.getKey(type));
		this.pos = pos;
		this.count = count;
		this.spread = spread;
		this.speed = speed;
	}

	public MorphParticles(Reader reader)
	{
		type = reader.readString();
		pos = reader.readVec3();
		count = reader.readInt();
		spread = reader.readVec3();
		speed = reader.readDouble();
	}

	@Override public void write(Writer writer, MocapRecordingData data)
	{
		writer.addString(type);
		writer.addVec3(pos);
		writer.addInt(count);
		writer.addVec3(spread);
		writer.addDouble(speed);
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		//? if >=26.1 {
		Identifier id = Identifier.tryParse(type);
		ParticleType<?> particleType = id != null ? BuiltInRegistries.PARTICLE_TYPE.getValue(id) : null;
		//?} elif <1.21.3 {
		/*ResourceLocation id = ResourceLocation.tryParse(type);
		ParticleType<?> particleType = id != null ? BuiltInRegistries.PARTICLE_TYPE.get(id) : null;
		*///?} elif >=1.21.3 && <26.1 {
		/*ResourceLocation id = ResourceLocation.tryParse(type);
		ParticleType<?> particleType = id != null ? BuiltInRegistries.PARTICLE_TYPE.getValue(id) : null;
		*///?}
		if (!(particleType instanceof SimpleParticleType particle)) { return Result.IGNORED; }

		Vec3 newPos = ctx.getTransformer().transformPos(pos);
		ctx.getLevel().sendParticles(particle, newPos.x, newPos.y, newPos.z, count, spread.x, spread.y, spread.z, speed);
		return Result.OK;
	}
}
