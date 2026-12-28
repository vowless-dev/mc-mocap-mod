package net.mt1006.mocapcomp.emotecraft;

import io.github.kosmx.emotes.server.serializer.UniversalEmoteSerializer;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocapcomp.emotecraft.actions.PlayCustomEmoteAction;
//? if >=1.21.8 {
import com.zigythebird.playeranimcore.animation.Animation;
//?} elif <1.21.8 {
/*import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
*///?}
import net.mt1006.mocapcomp.emotecraft.actions.PlayEmoteAction;
import net.mt1006.mocapcomp.emotecraft.actions.StopEmoteAction;

import java.util.UUID;

public class EmotecraftEvents
{
	//? if >=1.21.8 {
	public static void onEmotePlay(Animation animation, float tick, UUID playerUUID)
	//?} elif <1.21.4 {
	/*public static void onEmotePlay(KeyframeAnimation animation, UUID playerUUID)
	*///?} elif >=1.21.4 && <1.21.8 {
	/*public static void onEmotePlay(KeyframeAnimation animation, int tick, UUID playerUUID)
	*///?}
	{
		if (MocapEmotecraftCompMod.extension.isRecordingActive())
		{
			var recordings = MocapEmotecraftCompMod.extension.findRecordingByRecordedPlayerUUID(playerUUID);
			if (recordings.isEmpty()) { return; }

			//? if >=1.21.8 {
			boolean isKnown = UniversalEmoteSerializer.getEmote(animation.uuid()) != null;
			//?} elif <1.21.8 {
			/*boolean isKnown = UniversalEmoteSerializer.getEmote(animation.getUuid()) != null;
			*///?}
			MocapAction customEmote = isKnown ? null : PlayCustomEmoteAction.create(animation);
			recordings.forEach((rec) -> rec.addAction(customEmote != null ? customEmote : new PlayEmoteAction(animation)));
		}
	}

	public static void onEmoteStop(UUID emoteID, UUID playerUUID)
	{
		if (MocapEmotecraftCompMod.extension.isRecordingActive())
		{
			MocapEmotecraftCompMod.extension.findRecordingByRecordedPlayerUUID(playerUUID)
					.forEach((rec) -> rec.addAction(StopEmoteAction.INSTANCE));
		}
	}
}
