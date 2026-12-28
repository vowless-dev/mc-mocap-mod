package net.vowless.mocapwoodwalkers;

import net.minecraft.core.Holder;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//?} elif <26.1 {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;

/** Sound made by a morphed player. */
public class MorphSound implements MocapAction
{
	private final String sound;
	private final String category;
	private final Vec3 pos;
	private final float volume;
	private final float pitch;

	public MorphSound(Holder<SoundEvent> sound, SoundSource category, Vec3 pos, float volume, float pitch)
	{
		//? if >=1.21.3 {
		this.sound = sound.value().location().toString();
		//?} elif <1.21.3 {
		/*this.sound = sound.value().getLocation().toString();
		*///?}
		this.category = category.getName();
		this.pos = pos;
		this.volume = volume;
		this.pitch = pitch;
	}

	public MorphSound(Reader reader)
	{
		sound = reader.readString();
		category = reader.readString();
		pos = reader.readVec3();
		volume = reader.readFloat();
		pitch = reader.readFloat();
	}

	@Override public void write(Writer writer, MocapRecordingData data)
	{
		writer.addString(sound);
		writer.addString(category);
		writer.addVec3(pos);
		writer.addFloat(volume);
		writer.addFloat(pitch);
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		//? if >=26.1 {
		Identifier id = Identifier.tryParse(sound);
		//?} elif <26.1 {
		/*ResourceLocation id = ResourceLocation.tryParse(sound);
		*///?}
		if (id == null) { return Result.IGNORED; }

		Vec3 newPos = ctx.getTransformer().transformPos(pos);
		ctx.getLevel().playSound(null, newPos.x, newPos.y, newPos.z, SoundEvent.createVariableRangeEvent(id), getCategory(), volume, pitch);
		return Result.OK;
	}

	private SoundSource getCategory()
	{
		for (SoundSource source : SoundSource.values())
		{
			if (source.getName().equals(category)) { return source; }
		}
		return SoundSource.PLAYERS;
	}
}
