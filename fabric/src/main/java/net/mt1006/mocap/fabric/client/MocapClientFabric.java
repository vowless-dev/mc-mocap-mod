package net.mt1006.mocap.fabric.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.gui.GuiClientData;
import net.mt1006.mocap.gui.MocapScreen;

public class MocapClientFabric implements ClientModInitializer
{
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(ResourceLocation.fromNamespaceAndPath(MocapMod.MOD_ID, "main"));
	private static final KeyMapping OPEN_GUI = register("open_gui", InputConstants.KEY_K);
	private static final KeyMapping TOGGLE_RECORDING = register("toggle_recording", InputConstants.UNKNOWN.getValue());
	private static final KeyMapping STOP_PLAYBACK = register("stop_playback", InputConstants.UNKNOWN.getValue());

	@Override public void onInitializeClient()
	{
		ClientTickEvents.END_CLIENT_TICK.register(MocapClientFabric::onTick);
		ClientReceiveMessageEvents.GAME.register((message, overlay) ->
		{
			if (!overlay && Minecraft.getInstance().screen instanceof MocapScreen screen) { screen.onMessage(message); }
		});
	}

	private static KeyMapping register(String name, int key)
	{
		return KeyBindingHelper.registerKeyBinding(new KeyMapping("key.mocap." + name, key, CATEGORY));
	}

	private static void onTick(Minecraft minecraft)
	{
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
