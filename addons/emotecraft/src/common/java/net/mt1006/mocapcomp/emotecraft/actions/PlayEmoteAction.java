package net.mt1006.mocapcomp.emotecraft.actions;

//? if >=1.21.8 {
import com.zigythebird.playeranimcore.animation.Animation;
//?} elif <1.21.8 {
/*import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
*///?}
import io.github.kosmx.emotes.server.serializer.UniversalEmoteSerializer;
import net.minecraft.server.level.ServerPlayer;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocapcomp.emotecraft.MocapEmotecraftCompMod;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class PlayEmoteAction implements MocapAction
{
	private final UUID uuid;
	//? if >=1.21.8 {
	private final @Nullable Animation animation;
	//?} elif <1.21.8 {
	/*private final @Nullable KeyframeAnimation animation;
	*///?}

	//? if >=1.21.8 {
	public PlayEmoteAction(Animation animation)
	//?} elif <1.21.8 {
	/*public PlayEmoteAction(KeyframeAnimation animation)
	*///?}
	{
		//? if >=1.21.8 {
		this.uuid = animation.uuid();
		//?} elif <1.21.8 {
		/*this.uuid = animation.getUuid();
		*///?}
		this.animation = animation;
	}

	public PlayEmoteAction(Reader reader, MocapRecordingData data)
	{
		this.uuid = reader.readUUID();
		this.animation = reader.isDummy() ? null : UniversalEmoteSerializer.getEmote(uuid);
	}

	@Override public void write(Writer writer, MocapRecordingData data)
	{
		writer.addUUID(uuid);
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (ctx.getEntity() instanceof ServerPlayer player)
		{
			MocapEmotecraftCompMod.playEmote(ctx.getLevel().getServer(), player, animation);
			return Result.OK;
		}
		return Result.IGNORED;
	}
}
