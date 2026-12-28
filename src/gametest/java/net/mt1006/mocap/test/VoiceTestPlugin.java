package net.mt1006.mocap.test;

import de.maxhenkel.voicechat.api.VoicechatApi;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.ClientReceiveSoundEvent;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.opus.OpusEncoder;
import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.voice.client.ClientManager;
import de.maxhenkel.voicechat.voice.client.ClientVoicechat;
import de.maxhenkel.voicechat.voice.client.ClientVoicechatConnection;
import de.maxhenkel.voicechat.voice.common.MicPacket;
import de.maxhenkel.voicechat.voice.common.NetworkMessage;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.locks.LockSupport;

public class VoiceTestPlugin implements VoicechatPlugin
{
	public record Sound(UUID entity, boolean whispering, float distance, double volume, long time) {}

	public static final UUID NO_ENTITY = new UUID(0, 0);
	public static final List<Sound> SOUNDS = new CopyOnWriteArrayList<>();
	private static final int FRAME_SIZE = 960, SAMPLE_RATE = 48000;
	private static VoicechatApi api;
	private static long sequence = 0;

	@Override public String getPluginId()
	{
		return "mocap_test";
	}

	@Override public void initialize(VoicechatApi api)
	{
		VoiceTestPlugin.api = api;
	}

	@Override public void registerEvents(EventRegistration registration)
	{
		registration.registerEvent(ClientReceiveSoundEvent.EntitySound.class, (event) ->
				//? if <1.20.2 || >=1.21.1 {
				onSound(event.getEntityId(), event.isWhispering(), event.getDistance(), event.getRawAudio()));
				//?} elif >=1.20.2 && <1.21.1 {
				/*onSound(event.getId(), event.isWhispering(), event.getDistance(), event.getRawAudio()));
				*///?}
		registration.registerEvent(ClientReceiveSoundEvent.LocationalSound.class, (event) ->
				onSound(NO_ENTITY, false, event.getDistance(), event.getRawAudio()));
	}

	private static void onSound(UUID entity, boolean whispering, float distance, short[] audio)
	{
		if (audio == null || audio.length == 0) { return; }

		double sum = 0.0;
		for (short sample : audio) { sum += (double)sample * sample; }
		SOUNDS.add(new Sound(entity, whispering, distance, Math.sqrt(sum / audio.length), System.nanoTime()));
	}

	public static boolean isConnected()
	{
		ClientVoicechat client = ClientManager.getClient();
		ClientVoicechatConnection connection = client != null ? client.getConnection() : null;
		return connection != null && connection.isInitialized() && connection.isConnected();
	}

	/** Voice chat stays disabled until the player finishes its initial setup. Real microphone stays muted. */
	public static void enable()
	{
		VoicechatClient.CLIENT_CONFIG.onboardingFinished.set(true).save();
		VoicechatClient.CLIENT_CONFIG.muted.set(true).save();
		ClientManager.getPlayerStateManager().setDisabled(false);
	}

	/** Speaks for given number of 20 ms frames, second half is whispered. */
	public static void speak(int frames)
	{
		ClientVoicechatConnection connection = ClientManager.getClient().getConnection();
		Thread thread = new Thread(() ->
		{
			OpusEncoder encoder = api.createEncoder();
			long start = System.nanoTime();
			for (int i = 0; i < frames; i++)
			{
				short[] audio = new short[FRAME_SIZE];
				for (int j = 0; j < FRAME_SIZE; j++) { audio[j] = (short)(Math.sin((i * FRAME_SIZE + j) * 2.0 * Math.PI * 440.0 / SAMPLE_RATE) * 10000.0); }
				connection.sendToServer(new NetworkMessage(new MicPacket(encoder.encode(audio), i >= frames / 2, sequence++)));
				LockSupport.parkNanos(start + (i + 1) * 20_000_000L - System.nanoTime());
			}
			connection.sendToServer(new NetworkMessage(new MicPacket(new byte[0], false, sequence++)));
			encoder.close();
		}, "Test microphone");
		thread.setDaemon(true);
		thread.start();
	}

	public static String describeGaps(List<Sound> sounds)
	{
		StringBuilder builder = new StringBuilder();
		for (int i = 1; i < sounds.size(); i++) { builder.append((sounds.get(i).time() - sounds.get(i - 1).time()) / 1_000_000).append(' '); }
		return builder.toString();
	}

	public static long longestGap(List<Sound> sounds)
	{
		long longest = 0;
		for (int i = 1; i < sounds.size(); i++) { longest = Math.max(longest, sounds.get(i).time() - sounds.get(i - 1).time()); }
		return longest / 1_000_000;
	}
}
