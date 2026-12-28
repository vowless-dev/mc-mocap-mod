//? if >=1.20.2 {
package net.mt1006.mocap.forge.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
import net.mt1006.mocap.MocapMod;
//?} elif =1.21.10 {
/*import net.minecraft.resources.ResourceLocation;
import net.mt1006.mocap.MocapMod;
*///?}
import net.mt1006.mocap.events.LifecycleEvent;
import net.mt1006.mocap.gui.GuiClientData;
import net.mt1006.mocap.gui.MocapScreen;
//? if >=1.21.10 {
import net.minecraftforge.client.event.SystemMessageReceivedEvent;
//?} elif >=1.20.2 && <1.21.1 {
/*import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
*///?} elif >=1.21.1 && <1.21.8 {
/*import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.client.event.SystemMessageReceivedEvent;
*///?} elif =1.21.8 {
/*import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.client.event.SystemMessageReceivedEvent;
*///?}
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
//? if >=1.20.2 && <1.21.8 {
/*import net.minecraftforge.common.MinecraftForge;
*///?}

public class MocapClientForge
{
	//? if >=1.21.11 {
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MocapMod.MOD_ID, "main"));
	//?} elif >=1.20.2 && <1.21.10 {
	/*private static final String CATEGORY = "key.category.mocap.main";
	*///?} elif =1.21.10 {
	/*private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(ResourceLocation.fromNamespaceAndPath(MocapMod.MOD_ID, "main"));
	*///?}
	private static final KeyMapping OPEN_GUI = create("open_gui", InputConstants.KEY_K);
	private static final KeyMapping TOGGLE_RECORDING = create("toggle_recording", InputConstants.UNKNOWN.getValue());
	private static final KeyMapping STOP_PLAYBACK = create("stop_playback", InputConstants.UNKNOWN.getValue());

	//? if >=1.21.10 {
	public static void init()
	//?} elif >=1.20.2 && <1.21.8 {
	/*public static void init(IEventBus eventBus)
	*///?} elif =1.21.8 {
	/*public static void init(BusGroup modBusGroup)
	*///?}
	{
		//? if >=1.21.10 {
		RegisterKeyMappingsEvent.BUS.addListener(MocapClientForge::onRegisterKeys);
		TickEvent.ClientTickEvent.Post.BUS.addListener(MocapClientForge::onTick);
		SystemMessageReceivedEvent.BUS.addListener(MocapClientForge::onMessage);
		ClientPlayerNetworkEvent.LoggingOut.BUS.addListener(MocapClientForge::onDisconnect);
		//?} elif >=1.20.2 && <1.21.8 {
		/*eventBus.addListener(MocapClientForge::onRegisterKeys);
		MinecraftForge.EVENT_BUS.addListener(MocapClientForge::onTick);
		MinecraftForge.EVENT_BUS.addListener(MocapClientForge::onMessage);
		MinecraftForge.EVENT_BUS.addListener(MocapClientForge::onDisconnect);
		*///?} elif =1.21.8 {
		/*RegisterKeyMappingsEvent.getBus(modBusGroup).addListener(MocapClientForge::onRegisterKeys);
		TickEvent.ClientTickEvent.Post.BUS.addListener(MocapClientForge::onTick);
		SystemMessageReceivedEvent.BUS.addListener(MocapClientForge::onMessage);
		ClientPlayerNetworkEvent.LoggingOut.BUS.addListener(MocapClientForge::onDisconnect);
		*///?}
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

	//? if >=1.21.1 {
	private static void onMessage(SystemMessageReceivedEvent event)
	//?} elif >=1.20.2 && <1.21.1 {
	/*private static void onMessage(ClientChatReceivedEvent.System event)
	*///?}
	{
		//? if >=26.2 {
		if (!event.isOverlay() && Minecraft.getInstance().gui.screen() instanceof MocapScreen screen) { screen.onMessage(event.getMessage()); }
		//?} elif >=1.20.2 && <26.2 {
		/*if (!event.isOverlay() && Minecraft.getInstance().screen instanceof MocapScreen screen) { screen.onMessage(event.getMessage()); }
		*///?}
	}

	//? if >=1.21.8 {
	private static void onTick(TickEvent.ClientTickEvent.Post event)
	//?} elif >=1.20.2 && <1.21.8 {
	/*private static void onTick(TickEvent.ClientTickEvent event)
	*///?}
	{
		Minecraft minecraft = Minecraft.getInstance();
		//? if >=1.21.8 {
		if (minecraft.player == null) { return; }
		//?} elif >=1.20.2 && <1.21.8 {
		/*if (event.phase != TickEvent.Phase.END || minecraft.player == null) { return; }
		*///?}

		//? if >=26.2 {
		while (OPEN_GUI.consumeClick()) { minecraft.gui.setScreen(new MocapScreen()); }
		//?} elif >=1.20.2 && <26.2 {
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

//?}