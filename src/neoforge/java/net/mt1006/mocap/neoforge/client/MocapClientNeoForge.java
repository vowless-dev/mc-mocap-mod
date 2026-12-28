package net.mt1006.mocap.neoforge.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
import net.mt1006.mocap.MocapMod;
//?} elif <1.21.1 {
/*import net.mt1006.mocap.events.LifecycleEvent;
*///?} elif =1.21.10 {
/*import net.minecraft.resources.ResourceLocation;
import net.mt1006.mocap.MocapMod;
*///?}
import net.mt1006.mocap.gui.GuiClientData;
import net.mt1006.mocap.gui.MocapScreen;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
//? if >=1.21.1 {
import net.neoforged.neoforge.client.event.ClientTickEvent;
//?} elif <1.20.6 {
/*import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.event.TickEvent;
*///?} elif =1.20.6 {
/*import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
*///?}
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;

public class MocapClientNeoForge
{
	//? if >=1.21.11 {
	private static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Identifier.fromNamespaceAndPath(MocapMod.MOD_ID, "main"));
	//?} elif <1.21.10 {
	/*private static final String CATEGORY = "key.category.mocap.main";
	*///?} elif =1.21.10 {
	/*private static final KeyMapping.Category CATEGORY = new KeyMapping.Category(ResourceLocation.fromNamespaceAndPath(MocapMod.MOD_ID, "main"));
	*///?}
	private static final KeyMapping OPEN_GUI = create("open_gui", InputConstants.KEY_K);
	private static final KeyMapping TOGGLE_RECORDING = create("toggle_recording", InputConstants.UNKNOWN.getValue());
	private static final KeyMapping STOP_PLAYBACK = create("stop_playback", InputConstants.UNKNOWN.getValue());

	public static void init(IEventBus eventBus)
	{
		eventBus.addListener(MocapClientNeoForge::onRegisterKeys);
		NeoForge.EVENT_BUS.addListener(MocapClientNeoForge::onTick);
		NeoForge.EVENT_BUS.addListener(MocapClientNeoForge::onMessage);
	//? if <1.21.1 {
		/*NeoForge.EVENT_BUS.addListener(MocapClientNeoForge::onDisconnect);
	*///?}
	}

	private static KeyMapping create(String name, int key)
	{
		return new KeyMapping("key.mocap." + name, key, CATEGORY);
	}

	private static void onRegisterKeys(RegisterKeyMappingsEvent event)
	{
		//? if >=1.21.10 {
		event.registerCategory(CATEGORY);
		//?}
		event.register(OPEN_GUI);
		event.register(TOGGLE_RECORDING);
		event.register(STOP_PLAYBACK);
	}

	//? if <1.21.1 {
	/*private static void onDisconnect(ClientPlayerNetworkEvent.LoggingOut event)
	{
		LifecycleEvent.onClientDisconnect();
	}

	*///?}
	private static void onMessage(ClientChatReceivedEvent.System event)
	{
		//? if >=26.2 {
		if (!event.isOverlay() && Minecraft.getInstance().gui.screen() instanceof MocapScreen screen) { screen.onMessage(event.getMessage()); }
		//?} elif <26.2 {
		/*if (!event.isOverlay() && Minecraft.getInstance().screen instanceof MocapScreen screen) { screen.onMessage(event.getMessage()); }
		*///?}
	}

	//? if >=1.20.6 {
	private static void onTick(ClientTickEvent.Post event)
	//?} elif <1.20.6 {
	/*private static void onTick(TickEvent.ClientTickEvent event)
	*///?}
	{
		Minecraft minecraft = Minecraft.getInstance();
		//? if >=1.20.6 {
		if (minecraft.player == null) { return; }
		//?} elif <1.20.6 {
		/*if (event.phase != TickEvent.Phase.END || minecraft.player == null) { return; }
		*///?}

		//? if >=26.2 {
		while (OPEN_GUI.consumeClick()) { minecraft.gui.setScreen(new MocapScreen()); }
		//?} elif <26.2 {
		/*while (OPEN_GUI.consumeClick()) { minecraft.setScreen(new MocapScreen()); }
		*///?}
		while (STOP_PLAYBACK.consumeClick()) { minecraft.player.connection.sendCommand("mocap playback stop_all"); }
		while (TOGGLE_RECORDING.consumeClick())
		{
			minecraft.player.connection.sendCommand("mocap recording toggle");
			GuiClientData.requestAfterToggle();
		}
	}
}
