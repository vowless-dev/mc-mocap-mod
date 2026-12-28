package net.mt1006.mocap.mocap.actions;

import net.minecraft.world.entity.Entity;
//? if >=1.20.6 {
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
//?}
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
//? if >=1.20.6 {
import net.mt1006.mocap.utils.FakePlayer;
//?}
import org.jetbrains.annotations.Nullable;

/** Size of the recorded player, set with the scale attribute. */
public class PlayerScale implements MocapStateAction
{
	private final double scale;

	private PlayerScale(double scale)
	{
		this.scale = scale;
	}

	public PlayerScale(Reader reader)
	{
		scale = reader.readDouble();
	}

	public static @Nullable PlayerScale fromEntity(Entity entity)
	{
		//? if >=1.20.6 {
		if (!(entity instanceof Player player)) { return null; }
		// scale of actors is multiplied by the "scale" modifier, which isn't a part of their state
		return new PlayerScale(entity instanceof FakePlayer ? player.getAttributeBaseValue(Attributes.SCALE) : player.getAttributeValue(Attributes.SCALE));
		//?} elif <1.20.6 {
		/*return null; // there is no scale attribute in this version
		*///?}
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		return scale != ((PlayerScale)previousAction).scale;
	}

	@Override public boolean shouldBeInitialized()
	{
		return scale != 1.0;
	}

	@Override public void write(Writer writer, MocapRecordingData data)
	{
		writer.addDouble(scale);
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		//? if >=1.20.6 {
		if (!(ctx.getEntity() instanceof LivingEntity entity)) { return Result.IGNORED; }

		// base value is used, so it's still multiplied by the "scale" modifier
		AttributeInstance instance = entity.getAttribute(Attributes.SCALE);
		if (instance == null) { return Result.IGNORED; }
		instance.setBaseValue(scale);
		return Result.OK;
		//?} elif <1.20.6 {
		/*return Result.IGNORED;
		*///?}
	}
}
