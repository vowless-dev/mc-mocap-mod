package net.mt1006.mocap.mocap.actions;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
//? if >=1.21.8 {
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
//?}
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.utils.Utils;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Changes of data stored inside a tracked entity, e.g. items carried by a donkey or put into an item frame. */
public class EntityData implements MocapAction
{
	// they are either recorded by other actions, controlled by playback or change on their own
	private static final Set<String> IGNORED = Set.of("Pos", "Motion", "Rotation", "OnGround", "fall_distance", "FallDistance", "Air", "Fire",
			"PortalCooldown", "TicksFrozen", "HurtTime", "HurtByTimestamp", "DeathTime", "Health", "AbsorptionAmount", "Brain", "Age", "UUID",
			//? if >=1.20.6 {
			"Tags", "NoAI", "NoGravity", "Invulnerable", "Passengers", "leash", "Leash", "active_effects", "attributes");
			//?} elif <1.20.6 {
			/*"Tags", "NoAI", "NoGravity", "Invulnerable", "Passengers", "leash", "Leash", "active_effects", "attributes", "Attributes");
			*///?}

	private final String changedNbt;
	private final List<String> removedKeys;

	private EntityData(CompoundTag changedNbt, List<String> removedKeys)
	{
		this.changedNbt = changedNbt.toString();
		this.removedKeys = removedKeys;
	}

	public EntityData(Reader reader)
	{
		changedNbt = reader.readString();
		int count = reader.readInt();
		removedKeys = new ArrayList<>();
		for (int i = 0; i < count; i++) { removedKeys.add(reader.readString()); }
	}

	public static @Nullable EntityData fromDifference(CompoundTag oldNbt, CompoundTag newNbt)
	{
		CompoundTag changed = new CompoundTag();
		//? if >=1.21.5 {
		for (String key : newNbt.keySet())
		//?} elif <1.21.5 {
		/*for (String key : newNbt.getAllKeys())
		*///?}
		{
			Tag tag = newNbt.get(key);
			if (tag != null && !IGNORED.contains(key) && !tag.equals(oldNbt.get(key))) { changed.put(key, tag.copy()); }
		}

		List<String> removed = new ArrayList<>();
		//? if >=1.21.5 {
		for (String key : oldNbt.keySet())
		//?} elif <1.21.5 {
		/*for (String key : oldNbt.getAllKeys())
		*///?}
		{
			if (!IGNORED.contains(key) && !newNbt.contains(key)) { removed.add(key); }
		}
		return changed.isEmpty() && removed.isEmpty() ? null : new EntityData(changed, removed);
	}

	@Override public void write(Writer writer, MocapRecordingData data)
	{
		writer.addString(changedNbt);
		writer.addInt(removedKeys.size());
		removedKeys.forEach(writer::addString);
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		Entity entity = ctx.getEntity();
		if (entity instanceof Player || entity.isRemoved()) { return Result.IGNORED; }

		CompoundTag changes;
		try { changes = Utils.nbtFromString(changedNbt); }
		catch (Exception e)
		{
			Utils.exception(e, "Exception occurred when parsing entity NBT data!");
			return Result.ERROR;
		}

		float headRot = entity.getYHeadRot();
		//? if >=1.21.8 {
		TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, entity.registryAccess());
		entity.saveWithoutId(output);
		CompoundTag nbt = output.buildResult();
		//?} elif <1.21.8 {
		/*CompoundTag nbt = entity.saveWithoutId(new CompoundTag());
		*///?}
		changeNbt(nbt, changes);
		//? if >=1.21.8 {
		entity.load(TagValueInput.create(ProblemReporter.DISCARDING, entity.registryAccess(), nbt));
		//?} elif <1.21.8 {
		/*entity.load(nbt);
		*///?}
		entity.setYHeadRot(headRot);
		return Result.OK;
	}

	private void changeNbt(CompoundTag nbt, CompoundTag changes)
	{
		removedKeys.forEach(nbt::remove);
		//? if >=1.21.5 {
		for (String key : changes.keySet())
		//?} elif <1.21.5 {
		/*for (String key : changes.getAllKeys())
		*///?}
		{
			Tag tag = changes.get(key);
			if (tag != null) { nbt.put(key, tag); }
		}
	}
}
