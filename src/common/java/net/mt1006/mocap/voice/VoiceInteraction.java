package net.mt1006.mocap.voice;

//? if >=1.20.6 {
import net.minecraft.core.Holder;
//?}
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} elif <1.21.11 {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.mt1006.mocap.mocap.settings.Settings;

import java.util.Map;
import java.util.WeakHashMap;

/** Allows voices of actors to be heard by sculk sensors and wardens, if Voice Chat Interaction is installed. */
public class VoiceInteraction
{
	public static final double SILENCE = -127.0;
	//? if >=1.21.11 {
	private static final Identifier EVENT_ID = Identifier.fromNamespaceAndPath("vcinteraction", "voice");
	//?} elif <1.21.1 {
	/*private static final ResourceLocation EVENT_ID = new ResourceLocation("vcinteraction", "voice");
	*///?} elif >=1.21.1 && <1.21.11 {
	/*private static final ResourceLocation EVENT_ID = ResourceLocation.fromNamespaceAndPath("vcinteraction", "voice");
	*///?}
	private static final Map<Entity, Long> LAST_EVENT = new WeakHashMap<>();

	public static void onVoice(Entity entity, VoiceChat.Channel channel, VoiceFrame frame)
	{
		if (!Settings.VOICE_VIBRATIONS.val || frame.isEnd() || frame.whispering() || entity.isShiftKeyDown()) { return; }

		//? if >=1.21.3 {
		Holder<GameEvent> event = BuiltInRegistries.GAME_EVENT.get(EVENT_ID).orElse(null);
		//?} elif <1.20.6 {
		/*GameEvent event = BuiltInRegistries.GAME_EVENT.getOptional(EVENT_ID).orElse(null);
		*///?} elif >=1.20.6 && <1.21.3 {
		/*Holder<GameEvent> event = BuiltInRegistries.GAME_EVENT.getHolder(EVENT_ID).orElse(null);
		*///?}
		if (event == null) { return; }

		long time = entity.level().getGameTime();
		Long lastEvent = LAST_EVENT.get(entity);
		if ((lastEvent != null && time - lastEvent < Settings.VOICE_VIBRATIONS_COOLDOWN.val * 20.0) || channel.getLoudness(frame) < Settings.VOICE_VIBRATIONS_THRESHOLD.val) { return; }

		LAST_EVENT.put(entity, time);
		entity.gameEvent(event);
	}
}
