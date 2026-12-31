package net.vowless.mocapspellengine;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.spell_engine.internals.casting.SpellCast;
import net.spell_engine.internals.casting.SpellCaster;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Starting a cast, aiming it and ending it, as the client of the recorded player asked for them.
 * Actors send the same signals, so Spell Engine casts the spells for real. Targeted mobs are not kept
 * (they are other entities in the playback), only the aimed position, which is moved with the playback.
 */
public class SpellSignal implements MocapAction
{
	private final Type type;
	private final String spellId;
	private final @Nullable Vec3 location;

	private SpellSignal(Type type, String spellId, @Nullable Vec3 location)
	{
		this.type = type;
		this.spellId = spellId;
		this.location = location;
	}

	public SpellSignal(Reader reader)
	{
		type = Type.get(reader.readByte());
		spellId = reader.readString();
		location = reader.readBoolean() ? new Vec3(reader.readDouble(), reader.readDouble(), reader.readDouble()) : null;
	}

	public static void record(Player player, Type type, String spellId, @Nullable SpellCast.TargetSnapshot snapshot)
	{
		if (!(player instanceof ServerPlayer) || MocapSpellEngine.extension == null || !MocapSpellEngine.extension.isRecordingActive()) { return; }
		Vec3 location = snapshot != null ? snapshot.location() : null;
		SpellSignal signal = new SpellSignal(type, spellId, location);
		MocapSpellEngine.extension.findRecordingByRecordedPlayer(player).forEach((recording) -> recording.addAction(signal));
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addByte((byte)type.ordinal());
		writer.addString(spellId);
		writer.addBoolean(location != null);
		if (location != null)
		{
			writer.addDouble(location.x);
			writer.addDouble(location.y);
			writer.addDouble(location.z);
		}
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (!(ctx.getEntity() instanceof SpellCaster.Player caster)) { return Result.IGNORED; }
		//? if >=26.1 {
		net.minecraft.resources.Identifier id = net.minecraft.resources.Identifier.tryParse(spellId);
		//?} elif >=1.21.1 {
		/*net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.tryParse(spellId);
		*///?} else {
		/*net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.tryParse(spellId);
		*///?}
		if (id == null) { return Result.ERROR; }

		SpellCast.TargetSnapshot snapshot = new SpellCast.TargetSnapshot(List.of(), location != null ? ctx.getTransformer().transformPos(location) : null);
		SpellPlayback.beforeSignal((net.minecraft.world.entity.player.Player)ctx.getEntity());
		switch (type)
		{
			case CAST -> caster.getInteractor().requestCast(id, snapshot);
			case TARGETS -> caster.getInteractor().submitTargets(id, snapshot);
			case END -> caster.getInteractor().requestEnd(id, snapshot);
		}
		return Result.OK;
	}

	public enum Type
	{
		CAST, TARGETS, END;

		private static final Type[] VALUES = values();

		static Type get(byte id)
		{
			return id >= 0 && id < VALUES.length ? VALUES[id] : CAST;
		}
	}
}
