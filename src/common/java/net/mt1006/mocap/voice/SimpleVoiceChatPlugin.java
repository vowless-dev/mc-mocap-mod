package net.mt1006.mocap.voice;

import de.maxhenkel.voicechat.api.ForgeVoicechatPlugin;
import de.maxhenkel.voicechat.api.Position;
import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatServerApi;
import de.maxhenkel.voicechat.api.audiochannel.AudioChannel;
import de.maxhenkel.voicechat.api.audiochannel.EntityAudioChannel;
import de.maxhenkel.voicechat.api.audiochannel.LocationalAudioChannel;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.MicrophonePacketEvent;
import de.maxhenkel.voicechat.api.events.VoicechatServerStartedEvent;
import de.maxhenkel.voicechat.api.events.VoicechatServerStoppedEvent;
import de.maxhenkel.voicechat.api.opus.OpusDecoder;
import net.minecraft.world.entity.Entity;
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.mocap.settings.Settings;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** Only loaded by Simple Voice Chat, it can't be used directly in other classes as this mod is optional. */
@ForgeVoicechatPlugin // on Fabric it's found with an entrypoint
public class SimpleVoiceChatPlugin implements VoicechatPlugin
{
	private static final String CATEGORY = "mocap_actors";
	private static final double DEFAULT_WHISPER_DISTANCE = 24.0;

	@Override public String getPluginId()
	{
		return MocapMod.MOD_ID;
	}

	@Override public void registerEvents(EventRegistration registration)
	{
		registration.registerEvent(VoicechatServerStartedEvent.class, SimpleVoiceChatPlugin::onServerStarted);
		registration.registerEvent(VoicechatServerStoppedEvent.class, (event) -> VoiceChat.setBackend(null));
		registration.registerEvent(MicrophonePacketEvent.class, SimpleVoiceChatPlugin::onMicrophonePacket);
	}

	private static void onServerStarted(VoicechatServerStartedEvent event)
	{
		VoicechatServerApi api = event.getVoicechat();
		api.registerVolumeCategory(api.volumeCategoryBuilder().setId(CATEGORY).setName("Actors")
				.setDescription("Volume of voices played by Mocap Plus").build());
		VoiceChat.setBackend(new VoiceChat.Backend()
		{
			@Override public VoiceChat.Channel createChannel(Entity entity) { return SimpleVoiceChatPlugin.createChannel(api, entity, !Settings.SHOW_VOICE_ICON.val); }
			@Override public VoiceChat.Channel createLocationalChannel(Entity entity) { return SimpleVoiceChatPlugin.createChannel(api, entity, true); }
		});
	}

	private static void onMicrophonePacket(MicrophonePacketEvent event)
	{
		VoicechatConnection sender = event.getSenderConnection();
		if (sender == null) { return; }

		VoiceRecorder.onVoice(sender.getPlayer().getUuid(),
				new VoiceFrame(event.getPacket().getOpusEncodedData().clone(), event.getPacket().isWhispering()));
	}

	private static @Nullable VoiceChat.Channel createChannel(VoicechatServerApi api, Entity entity, boolean locational)
	{
		double defaultDistance = api.getVoiceChatDistance();
		double defaultWhisperDistance = api.getServerConfig().getDouble("whisper_distance", DEFAULT_WHISPER_DISTANCE);

		// whispering range is changed proportionally
		double distance = Settings.VOICE_DISTANCE.val > 0.0 ? Settings.VOICE_DISTANCE.val : defaultDistance;
		double whisperDistance = defaultWhisperDistance * (distance / defaultDistance);

		AudioChannel channel = locational
				? api.createLocationalAudioChannel(UUID.randomUUID(), api.fromServerLevel(entity.level()), getPosition(api, entity))
				//? if =1.21.1 || >=1.21.4 {
				: api.createEntityAudioChannel(entity.getUUID(), api.fromEntity(entity)); // older versions find the entity with this ID
				//?} elif <1.21.1 || =1.21.3 {
				/*: api.createEntityAudioChannel(entity.getUUID(), api.fromEntity(entity)); // older versions look for the entity with id of the channel
				*///?}
		if (channel == null) { return null; }

		channel.setCategory(CATEGORY);
		return new Channel(api, entity, channel, api.createDecoder(), (float)distance, (float)whisperDistance);
	}

	private static Position getPosition(VoicechatServerApi api, Entity entity)
	{
		return api.createPosition(entity.getX(), entity.getEyeY(), entity.getZ());
	}

	private record Channel(VoicechatServerApi api, Entity entity, AudioChannel channel, OpusDecoder decoder,
						   float distance, float whisperDistance) implements VoiceChat.Channel
	{
		@Override public void send(VoiceFrame frame)
		{
			float currentDistance = frame.whispering() ? whisperDistance : distance;
			if (channel instanceof EntityAudioChannel entityChannel)
			{
				entityChannel.setWhispering(frame.whispering());
				entityChannel.setDistance(currentDistance);
			}
			else if (channel instanceof LocationalAudioChannel locationalChannel)
			{
				locationalChannel.updateLocation(getPosition(api, entity));
				locationalChannel.setDistance(currentDistance);
			}
			channel.send(frame.data());
		}

		@Override public void flush()
		{
			channel.flush();
		}

		@Override public double getLoudness(VoiceFrame frame)
		{
			short[] samples = decoder.decode(frame.data());
			if (samples == null || samples.length == 0) { return VoiceInteraction.SILENCE; }

			double sum = 0.0;
			for (short sample : samples)
			{
				double value = (double)sample / Short.MAX_VALUE;
				sum += value * value;
			}

			// halved for compatibility with Voice Chat Interaction
			double rms = Math.sqrt(sum / (samples.length / 2.0));
			//? if >=1.20.6 {
			return rms > 0.0 ? Math.clamp(20.0 * Math.log10(rms), VoiceInteraction.SILENCE, 0.0) : VoiceInteraction.SILENCE;
			//?} elif <1.20.6 {
			/*return rms > 0.0 ? net.minecraft.util.Mth.clamp(20.0 * Math.log10(rms), VoiceInteraction.SILENCE, 0.0) : VoiceInteraction.SILENCE;
			*///?}
		}

		@Override public void close()
		{
			decoder.close();
		}
	}
}
