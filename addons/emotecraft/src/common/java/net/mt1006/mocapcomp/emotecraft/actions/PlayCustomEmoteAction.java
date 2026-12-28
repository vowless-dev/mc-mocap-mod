package net.mt1006.mocapcomp.emotecraft.actions;

//? if >=1.21.8 {
import com.zigythebird.playeranimcore.animation.Animation;
//?} elif <1.21.4 {
/*import dev.kosmx.playerAnim.core.data.AnimationFormat;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
*///?} elif >=1.21.4 && <1.21.8 {
/*import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
*///?}
import io.github.kosmx.emotes.server.serializer.UniversalEmoteSerializer;
import net.minecraft.server.level.ServerPlayer;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocapcomp.emotecraft.MocapEmotecraftCompMod;
import org.jetbrains.annotations.Nullable;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

/** Emote that only the recorded player has. The whole emote is saved, as the server couldn't find it by its ID later. */
public class PlayCustomEmoteAction implements MocapAction
{
	private static final String FILE_NAME = "emote.emotecraft"; // binary format of Emotecraft
	private final byte[] data;
	//? if >=1.21.8 {
	private final @Nullable Animation animation;
	//?} elif <1.21.8 {
	/*private final @Nullable KeyframeAnimation animation;
	*///?}

	//? if >=1.21.8 {
	private PlayCustomEmoteAction(byte[] data, @Nullable Animation animation)
	//?} elif <1.21.8 {
	/*private PlayCustomEmoteAction(byte[] data, @Nullable KeyframeAnimation animation)
	*///?}
	{
		this.data = data;
		this.animation = animation;
	}

	/** Returns null if this emote can't be saved. */
	//? if >=1.21.8 {
	public static @Nullable PlayCustomEmoteAction create(Animation animation)
	//?} elif <1.21.8 {
	/*public static @Nullable PlayCustomEmoteAction create(KeyframeAnimation animation)
	*///?}
	{
		try
		{
			ByteArrayOutputStream stream = new ByteArrayOutputStream();
			//? if >=1.21.4 {
			UniversalEmoteSerializer.writeKeyframeAnimation(stream, animation, FILE_NAME);
			//?} elif <1.21.4 {
			/*UniversalEmoteSerializer.writeKeyframeAnimation(stream, animation, AnimationFormat.BINARY);
			*///?}
			return new PlayCustomEmoteAction(stream.toByteArray(), animation);
		}
		catch (Exception e)
		{
			MocapEmotecraftCompMod.LOGGER.warn("Failed to save custom emote", e);
			return null;
		}
	}

	public static PlayCustomEmoteAction read(Reader reader)
	{
		byte[] data = new byte[reader.readPackedInt()];
		for (int i = 0; i < data.length; i++) { data[i] = reader.readByte(); }
		if (reader.isDummy()) { return new PlayCustomEmoteAction(data, null); }

		try
		{
			return new PlayCustomEmoteAction(data, UniversalEmoteSerializer.readData(new ByteArrayInputStream(data), FILE_NAME)
					//? if >=1.21.10 {
					.values().stream().findFirst().orElse(null));
					//?} elif <1.21.10 {
					/*.stream().findFirst().orElse(null));
					*///?}
		}
		catch (Exception e)
		{
			MocapEmotecraftCompMod.LOGGER.warn("Failed to load custom emote", e);
			return new PlayCustomEmoteAction(data, null);
		}
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addPackedInt(data.length);
		for (byte b : data) { writer.addByte(b); }
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (animation == null || !(ctx.getEntity() instanceof ServerPlayer player)) { return Result.IGNORED; }
		MocapEmotecraftCompMod.playEmote(ctx.getLevel().getServer(), player, animation);
		return Result.OK;
	}
}
