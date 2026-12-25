package net.mt1006.mocap.voice;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.mt1006.mocap.mocap.settings.Settings;

import java.util.Map;
import java.util.WeakHashMap;

/** Allows voices of actors to be heard by sculk sensors and wardens, if Voice Chat Interaction is installed. */
public class VoiceInteraction
{
	public static final double SILENCE = -127.0;
	private static final double THRESHOLD = -50.0; // same as default values used by Voice Chat Interaction
	private static final long COOLDOWN = 20;
	private static final ResourceLocation EVENT_ID = ResourceLocation.fromNamespaceAndPath("vcinteraction", "voice");
	private static final Map<Entity, Long> LAST_EVENT = new WeakHashMap<>();

	public static void onVoice(Entity entity, VoiceChat.Channel channel, VoiceFrame frame)
	{
		if (!Settings.VOICE_VIBRATIONS.val || frame.isEnd() || frame.whispering() || entity.isShiftKeyDown()) { return; }

		Holder<GameEvent> event = BuiltInRegistries.GAME_EVENT.get(EVENT_ID).orElse(null);
		if (event == null) { return; }

		long time = entity.level().getGameTime();
		Long lastEvent = LAST_EVENT.get(entity);
		if ((lastEvent != null && time - lastEvent < COOLDOWN) || channel.getLoudness(frame) < THRESHOLD) { return; }

		LAST_EVENT.put(entity, time);
		entity.gameEvent(event);
	}
}
