package net.vowless.mocapcarryon;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import org.jetbrains.annotations.Nullable;
import tschipp.carryon.common.carry.CarryOnData;
import tschipp.carryon.common.carry.CarryOnDataManager;

/** Block, mob or player carried by the player. */
public class CarriedObject implements MocapStateAction
{
	private final CompoundTag data;

	private CarriedObject(CompoundTag data)
	{
		this.data = data;
	}

	public CarriedObject(Reader reader)
	{
		String str = reader.readString();
		CompoundTag tag = new CompoundTag();
		if (!str.isEmpty()) // it's empty when mocap registers the action
		{
			//? if >=1.21.5 {
			try { tag = TagParser.parseCompoundFully(str); }
			//?} elif <1.21.5 {
			/*try { tag = TagParser.parseTag(str); }
			*///?}
			catch (Exception e) { MocapCarryOn.LOGGER.warn("Failed to load carried object", e); }
		}
		this.data = tag;
	}

	public static @Nullable CarriedObject fromEntity(Entity entity)
	{
		if (!(entity instanceof Player player)) { return null; }

		CompoundTag data = CarryOnDataManager.getCarryData(player).getNbt().copy();
		// they change on their own and aren't visible
		data.remove("tick");
		data.remove("selected");
		data.remove("keyPressed");
		return new CarriedObject(data);
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		return !data.equals(((CarriedObject)previousAction).data);
	}

	@Override public boolean shouldBeInitialized()
	{
		return !data.isEmpty();
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addString(data.toString());
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (!(ctx.getEntity() instanceof Player actor)) { return Result.IGNORED; }
		CarryOnDataManager.setCarryData(actor, new CarryOnData(data.copy()));
		return Result.OK;
	}
}
