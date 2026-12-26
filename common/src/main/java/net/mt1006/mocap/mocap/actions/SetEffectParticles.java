package net.mt1006.mocap.mocap.actions;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import net.mt1006.mocap.utils.EntityData;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.TreeSet;

public class SetEffectParticles implements MocapStateAction
{
	private static final String PARTICLE_TYPE = "minecraft:entity_effect";
	private final Set<String> particleJsonSet = new TreeSet<>();
	private final boolean ambience;

	public static @Nullable SetEffectParticles fromEntity(Entity entity)
	{
		return (entity instanceof LivingEntity livingEntity) ? new SetEffectParticles(livingEntity) : null;
	}

	private SetEffectParticles(LivingEntity entity)
	{
		// this version only has a color, but it's saved as a particle like in newer ones
		int color = EntityData.LIVING_ENTITY_EFFECT_COLOR.valOrDef(entity, 0);
		if (color != 0) { particleJsonSet.add("{\"type\":\"" + PARTICLE_TYPE + "\",\"color\":" + (color | 0xff000000) + "}"); }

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

		int color = 0;
		for (String jsonStr : particleJsonSet)
		{
			try
			{
				JsonObject json = new JsonParser().parse(jsonStr).getAsJsonObject();
				if (json.get("type").getAsString().equals(PARTICLE_TYPE)) { color = json.get("color").getAsInt() & 0xffffff; }
			}
			catch (RuntimeException ignore) {}
		}

		EntityData.LIVING_ENTITY_EFFECT_COLOR.set(entity, color);
		EntityData.LIVING_ENTITY_EFFECT_AMBIENCE.set(ctx.getEntity(), ambience);
		return Result.OK;
	}
}
