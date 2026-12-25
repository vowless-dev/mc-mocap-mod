package net.mt1006.mocap.neoforge.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.gui.GuiClientData;
import net.mt1006.mocap.gui.MocapScreen;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;

public class MocapClientNeoForge
{
	private static final KeyMapping.Category CATEGORY = new KeyMapping.Category(ResourceLocation.fromNamespaceAndPath(MocapMod.MOD_ID, "main"));
	private static final KeyMapping OPEN_GUI = create("open_gui", InputConstants.KEY_K);
	private static final KeyMapping TOGGLE_RECORDING = create("toggle_recording", InputConstants.UNKNOWN.getValue());
	private static final KeyMapping STOP_PLAYBACK = create("stop_playback", InputConstants.UNKNOWN.getValue());

	public static void init(IEventBus eventBus)
	{
		eventBus.addListener(MocapClientNeoForge::onRegisterKeys);
		NeoForge.EVENT_BUS.addListener(MocapClientNeoForge::onTick);
		NeoForge.EVENT_BUS.addListener(MocapClientNeoForge::onMessage);
	}

	private static KeyMapping create(String name, int key)
	{
		return new KeyMapping("key.mocap." + name, key, CATEGORY);
	}

	private static void onRegisterKeys(RegisterKeyMappingsEvent event)
	{
		event.registerCategory(CATEGORY);
		event.register(OPEN_GUI);
		event.register(TOGGLE_RECORDING);
		event.register(STOP_PLAYBACK);
	}

	private static void onMessage(ClientChatReceivedEvent.System event)
	{
		if (!event.isOverlay() && Minecraft.getInstance().screen instanceof MocapScreen screen) { screen.onMessage(event.getMessage()); }
	}

	private static void onTick(ClientTickEvent.Post event)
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
