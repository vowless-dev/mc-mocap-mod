package net.mt1006.mocap.events;

import net.minecraft.server.MinecraftServer;
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.api.v1.io.CommandOutput;
import net.mt1006.mocap.command.CommandSuggestions;
import net.mt1006.mocap.gui.GuiClientData;
import net.mt1006.mocap.mocap.files.Files;
import net.mt1006.mocap.mocap.playing.PlaybackManager;
import net.mt1006.mocap.mocap.playing.PovManager;
import net.mt1006.mocap.mocap.playing.skins.CustomClientSkinManager;
import net.mt1006.mocap.mocap.recording.RecordingManager;
import net.mt1006.mocap.mocap.settings.Settings;
import net.mt1006.mocap.voice.VoiceRecorder;

public class LifecycleEvent
{
	public static void onServerStart(MinecraftServer server)
	{
		MocapMod.server = server;
		Files.init();
		Settings.load();
		CommandSuggestions.refresh();
	}

	public static void onServerStop()
	{
		PovManager.restoreAll();
		PlaybackManager.stopAll(CommandOutput.DUMMY, null);
		Settings.unload();
		Files.deinit();
		RecordingManager.onServerStop();
		VoiceRecorder.deactivateAll();
		MocapMod.server = null;
	}

	public static void onClientDisconnect()
	{
		// clearing integrated server cache on render (client) thread (it's never called on a dedicated server)
		PlayerConnectionEvent.players.clear();
		PlayerConnectionEvent.nocolPlayers.clear();

		CustomClientSkinManager.clearCache();
		GuiClientData.clear();
	}
}
