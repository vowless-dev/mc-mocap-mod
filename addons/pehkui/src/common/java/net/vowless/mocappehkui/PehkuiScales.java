package net.vowless.mocappehkui;

import net.minecraft.world.entity.Entity;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import org.jetbrains.annotations.Nullable;
import virtuoel.pehkui.api.ScaleData;
import virtuoel.pehkui.api.ScaleType;
import virtuoel.pehkui.api.ScaleTypes;

import java.util.Arrays;

/** Sizes of an entity from Pehkui. Recorded every tick they change, so changes that take a few ticks play back the same. */
public class PehkuiScales implements MocapStateAction
{
	// the types changed by "/scale set" and "/scale set pehkui:width|height|model_width|model_height"; new ones can only be added at the end
	private static final ScaleType[] TYPES = { ScaleTypes.BASE, ScaleTypes.WIDTH, ScaleTypes.HEIGHT, ScaleTypes.MODEL_WIDTH, ScaleTypes.MODEL_HEIGHT };

	private final float[] scales;

	private PehkuiScales(float[] scales)
	{
		this.scales = scales;
	}

	public static PehkuiScales read(Reader reader, MocapRecordingData data)
	{
		int count = reader.readPackedInt();
		float[] scales = new float[TYPES.length];
		Arrays.fill(scales, 1.0f);
		for (int i = 0; i < count; i++)
		{
			float scale = reader.readFloat();
			if (i < scales.length) { scales[i] = scale; }
		}
		return new PehkuiScales(scales);
	}

	public static @Nullable PehkuiScales fromEntity(Entity entity)
	{
		float[] scales = new float[TYPES.length];
		for (int i = 0; i < TYPES.length; i++) { scales[i] = TYPES[i].getScaleData(entity).getBaseScale(); }
		return new PehkuiScales(scales);
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		return !Arrays.equals(scales, ((PehkuiScales)previousAction).scales);
	}

	@Override public boolean shouldBeInitialized()
	{
		for (float scale : scales) { if (scale != 1.0f) { return true; } }
		return false;
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addPackedInt(scales.length);
		for (float scale : scales) { writer.addFloat(scale); }
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		Entity entity = ctx.getEntity();
		if (entity == null) { return Result.IGNORED; }

		for (int i = 0; i < TYPES.length; i++)
		{
			ScaleData data = TYPES[i].getScaleData(entity);
			if (data.getBaseScale() == scales[i] && data.getTargetScale() == scales[i]) { continue; }
			data.setScaleTickDelay(0);
			data.setScale(scales[i]); // base and target, so it isn't changed again over the next ticks
		}
		return Result.OK;
	}
}
