package net.mt1006.mocap.test;

import net.fabricmc.loader.api.FabricLoader;
import net.mt1006.mocap.mocap.actions.Voice;
import net.mt1006.mocap.mocap.files.RecordingData;
import net.mt1006.mocap.mocap.playing.playable.RecordingFile;
import net.mt1006.mocap.api.v1.io.CommandOutput;

import java.util.List;
import java.util.UUID;

/** Sends a sound the same way as a microphone does and checks what is heard by the client during playback. */
public class MocapVoiceTest extends MocapTestBase
{
	private static final int FRAMES = 60;

	@Override protected void runTests()
	{
		if (!FabricLoader.getInstance().isModLoaded("voicechat"))
		{
			System.out.println("Simple Voice Chat isn't installed, skipping voice tests");
			return;
		}
		test("voice", this::testVoice);
	}

	private void testVoice()
	{
		for (int i = 0; i < 200 && !VoiceTestPlugin.isConnected(); i++) { ctx.waitTick(); }
		check(VoiceTestPlugin.isConnected(), "client should be connected to the voice chat");
		ctx.runOnClient((minecraft) -> VoiceTestPlugin.enable());
		ctx.waitTicks(10);

		record("voice");
		int recorded = countFrames("voice");
		check(recorded == FRAMES + 1, "all frames and the end of speech should be recorded, got " + recorded);

		List<VoiceTestPlugin.Sound> sounds = play("voice", 90);
		System.out.println("VOICE: heard " + sounds.size() + " of " + FRAMES + " frames, longest gap: " + VoiceTestPlugin.longestGap(sounds) + " ms");
		System.out.println("VOICE: gaps: " + VoiceTestPlugin.describeGaps(sounds));
		check(sounds.size() >= FRAMES * 0.9, "recorded voice should be heard, got only " + sounds.size() + " frames");
		check(VoiceTestPlugin.longestGap(sounds) < 250, "voice should be smooth, longest gap: " + VoiceTestPlugin.longestGap(sounds) + " ms");
		check(sounds.stream().filter((s) -> s.volume() > 1000.0).count() >= FRAMES * 0.8, "voice shouldn't be silent");
		check(sounds.stream().noneMatch((s) -> s.entity().equals(VoiceTestPlugin.NO_ENTITY)), "voice should be assigned to an entity");
		check(!sounds.get(0).whispering() && sounds.get(sounds.size() - 1).whispering(), "whispering should be recorded");
		check(sounds.get(sounds.size() - 1).distance() < sounds.get(0).distance(), "whispering should have shorter range");

		command("mocap recordings trim voice 1.0 end voice_trimmed");
		int trimmed = countFrames("voice_trimmed");
		check(trimmed > 5 && trimmed < recorded - 5, "only part of the voice should be left after trimming, got " + trimmed);

		command("mocap settings playback show_voice_icon false");
		List<VoiceTestPlugin.Sound> soundsWithoutIcon = play("voice", 90);
		check(soundsWithoutIcon.size() >= FRAMES * 0.9, "voice should be heard when its icon is disabled, got " + soundsWithoutIcon.size() + " frames");
		check(soundsWithoutIcon.stream().allMatch((s) -> s.entity().equals(VoiceTestPlugin.NO_ENTITY)), "voice shouldn't be assigned to an entity");
		command("mocap settings playback show_voice_icon true");

		command("mocap settings playback play_voice false");
		check(play("voice", 60).isEmpty(), "voice shouldn't be heard when it's disabled");
		command("mocap settings playback play_voice true");

		command("mocap settings recording record_voice false");
		record("no_voice");
		check(countFrames("no_voice") == 0, "voice shouldn't be recorded when it's disabled");
		command("mocap settings recording record_voice true");
	}

	private void record(String name)
	{
		command("mocap recording start");
		ctx.waitTicks(10);
		VoiceTestPlugin.speak(FRAMES);
		ctx.waitTicks(35);
		command("mocap recording stop");
		command("mocap recording save " + name);
	}

	private List<VoiceTestPlugin.Sound> play(String name, int ticks)
	{
		VoiceTestPlugin.SOUNDS.clear();
		command("mocap playback start " + name);
		UUID actor = fakePlayers().get(0).getUUID();
		ctx.waitTicks(ticks);
		command("mocap playback stop_all");
		check(VoiceTestPlugin.SOUNDS.stream().allMatch((s) -> s.entity().equals(actor) || s.entity().equals(VoiceTestPlugin.NO_ENTITY)), "voice should come from the actor");
		return List.copyOf(VoiceTestPlugin.SOUNDS);
	}

	private int countFrames(String name)
	{
		return server((server) ->
		{
			RecordingData data = new RecordingData();
			check(data.load(CommandOutput.LOGS, RecordingFile.get(CommandOutput.LOGS, name)), "recording should be loaded: " + name);
			return (int)data.actions.stream().filter((a) -> a instanceof Voice).count();
		});
	}
}
