package net.mt1006.mocap.forge.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.events.LifecycleEvent;
import net.mt1006.mocap.gui.GuiClientData;
import net.mt1006.mocap.gui.MocapScreen;
import net.minecraftforge.client.event.SystemMessageReceivedEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;

public class MocapClientForge
{
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(ResourceLocation.fromNamespaceAndPath(MocapMod.MOD_ID, "main"));
	private static final KeyMapping OPEN_GUI = create("open_gui", InputConstants.KEY_K);
	private static final KeyMapping TOGGLE_RECORDING = create("toggle_recording", InputConstants.UNKNOWN.getValue());
	private static final KeyMapping STOP_PLAYBACK = create("stop_playback", InputConstants.UNKNOWN.getValue());

	public static void init()
	{
		RegisterKeyMappingsEvent.BUS.addListener(MocapClientForge::onRegisterKeys);
		TickEvent.ClientTickEvent.Post.BUS.addListener(MocapClientForge::onTick);
		SystemMessageReceivedEvent.BUS.addListener(MocapClientForge::onMessage);
		ClientPlayerNetworkEvent.LoggingOut.BUS.addListener(MocapClientForge::onDisconnect);
	}

	private static KeyMapping create(String name, int key)
	{
		return new KeyMapping("key.mocap." + name, key, CATEGORY);
	}

	private static void onRegisterKeys(RegisterKeyMappingsEvent event)
	{
		event.register(OPEN_GUI);
		event.register(TOGGLE_RECORDING);
		event.register(STOP_PLAYBACK);
	}

	private static void onDisconnect(ClientPlayerNetworkEvent.LoggingOut event)
	{
		LifecycleEvent.onClientDisconnect();
	}

	private static void onMessage(SystemMessageReceivedEvent event)
	{
		if (!event.isOverlay() && Minecraft.getInstance().screen instanceof MocapScreen screen) { screen.onMessage(event.getMessage()); }
	}

	private static void onTick(TickEvent.ClientTickEvent.Post event)
	{
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null) { return; }

		while (OPEN_GUI.consumeClick()) { minecraft.setScreen(new MocapScreen()); }
		while (STOP_PLAYBACK.consumeClick()) { minecraft.player.connection.sendCommand("mocap playback stop_all"); }
		while (TOGGLE_RECORDING.consumeClick())
		{
			minecraft.player.connection.sendCommand("mocap recording toggle");
			GuiClientData.requestAfterToggle();
		}
	}
}
