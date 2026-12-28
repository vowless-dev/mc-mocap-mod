package net.mt1006.mocap.mocap.actions;

//? if >=1.20.6 {
import com.google.gson.JsonElement;
//?} elif <1.20.6 {
/*import com.google.gson.JsonObject;
*///?}
import com.google.gson.JsonParser;
//? if >=1.20.6 {
import com.mojang.serialization.JsonOps;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
//?}
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import net.mt1006.mocap.utils.EntityData;
import org.jetbrains.annotations.Nullable;

//? if >=1.20.6 {
import java.util.ArrayList;
import java.util.List;
//?}
import java.util.Set;
import java.util.TreeSet;

public class SetEffectParticles implements MocapStateAction
{
	//? if <1.20.6 {
	/*private static final String PARTICLE_TYPE = "minecraft:entity_effect";
	*///?}
	private final Set<String> particleJsonSet = new TreeSet<>();
	private final boolean ambience;

	public static @Nullable SetEffectParticles fromEntity(Entity entity)
	{
		return (entity instanceof LivingEntity livingEntity) ? new SetEffectParticles(livingEntity) : null;
	}

	private SetEffectParticles(LivingEntity entity)
	{
		//? if >=1.20.6 {
		for (ParticleOptions particle : EntityData.LIVING_ENTITY_EFFECT_PARTICLES.valOrDef(entity, List.of()))
		{
			JsonElement jsonElement = ParticleTypes.CODEC.encodeStart(JsonOps.INSTANCE, particle).result().orElse(null);
			if (jsonElement == null) { continue; }

			particleJsonSet.add(jsonElement.toString());
		}
		//?} elif <1.20.6 {
		/*// this version only has a color, but it's saved as a particle like in newer ones
		int color = EntityData.LIVING_ENTITY_EFFECT_COLOR.valOrDef(entity, 0);
		if (color != 0) { particleJsonSet.add("{\"type\":\"" + PARTICLE_TYPE + "\",\"color\":" + (color | 0xff000000) + "}"); }
		*///?}

		this.ambience = EntityData.LIVING_ENTITY_EFFECT_AMBIENCE.valOrDef(entity, false);
	}

	public SetEffectParticles(Reader reader)
	{
		int count = reader.readPackedInt();
		for (int i = 0; i < count; i++)
		{
			String particleJson = reader.readString();
			particleJsonSet.add(particleJson);
		}

		ambience = reader.readBoolean();
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		return !particleJsonSet.equals(((SetEffectParticles)previousAction).particleJsonSet)
				|| ambience != ((SetEffectParticles)previousAction).ambience;
	}

	@Override public boolean shouldBeInitialized()
	{
		return !particleJsonSet.isEmpty() || ambience;
	}

	@Override public void write(Writer writer, MocapRecordingData data)
	{
		writer.addPackedInt(particleJsonSet.size());
		particleJsonSet.forEach(writer::addString);

		writer.addBoolean(ambience);
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (!(ctx.getEntity() instanceof LivingEntity entity)) { return Result.IGNORED; }

		//? if >=1.20.6 {
		List<ParticleOptions> particles = new ArrayList<>();
		//?} elif <1.20.6 {
		/*int color = 0;
		*///?}
		for (String jsonStr : particleJsonSet)
		{
			try
			{
				//? if >=1.20.6 {
				particles.add(ParticleTypes.CODEC.decode(JsonOps.INSTANCE, new JsonParser().parse(jsonStr)).getOrThrow().getFirst());
				//?} elif <1.20.6 {
				/*JsonObject json = new JsonParser().parse(jsonStr).getAsJsonObject();
				if (json.get("type").getAsString().equals(PARTICLE_TYPE)) { color = json.get("color").getAsInt() & 0xffffff; }
				*///?}
			}
			//? if >=1.20.6 {
			catch (Exception ignore) {}
			//?} elif <1.20.6 {
			/*catch (RuntimeException ignore) {}
			*///?}
		}

		//? if >=1.20.6 {
		EntityData.LIVING_ENTITY_EFFECT_PARTICLES.set(entity, particles);
		//?} elif <1.20.6 {
		/*EntityData.LIVING_ENTITY_EFFECT_COLOR.set(entity, color);
		*///?}
		EntityData.LIVING_ENTITY_EFFECT_AMBIENCE.set(ctx.getEntity(), ambience);
		return Result.OK;
	}
}
