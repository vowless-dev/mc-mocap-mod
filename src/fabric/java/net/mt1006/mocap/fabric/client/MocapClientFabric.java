package net.mt1006.mocap.fabric.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//? if >=26.1 {
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//?} elif <26.1 {
/*import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
*///?}
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
import net.mt1006.mocap.MocapMod;
//?} elif =1.21.10 {
/*import net.minecraft.resources.ResourceLocation;
import net.mt1006.mocap.MocapMod;
*///?}
import net.mt1006.mocap.gui.GuiClientData;
import net.mt1006.mocap.gui.MocapScreen;

public class MocapClientFabric implements ClientModInitializer
{
	//? if >=1.21.11 {
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MocapMod.MOD_ID, "main"));
	//?} elif <1.21.10 {
	/*private static final String CATEGORY = "key.category.mocap.main";
	*///?} elif =1.21.10 {
	/*private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(ResourceLocation.fromNamespaceAndPath(MocapMod.MOD_ID, "main"));
	*///?}
	private static final KeyMapping OPEN_GUI = register("open_gui", InputConstants.KEY_K);
	private static final KeyMapping TOGGLE_RECORDING = register("toggle_recording", InputConstants.UNKNOWN.getValue());
	private static final KeyMapping STOP_PLAYBACK = register("stop_playback", InputConstants.UNKNOWN.getValue());

	@Override public void onInitializeClient()
	{
		ClientTickEvents.END_CLIENT_TICK.register(MocapClientFabric::onTick);
		ClientReceiveMessageEvents.GAME.register((message, overlay) ->
		{
			//? if >=26.2 {
			if (!overlay && Minecraft.getInstance().gui.screen() instanceof MocapScreen screen) { screen.onMessage(message); }
			//?} elif <26.2 {
			/*if (!overlay && Minecraft.getInstance().screen instanceof MocapScreen screen) { screen.onMessage(message); }
			*///?}
		});
	}

	private static KeyMapping register(String name, int key)
	{
		//? if >=26.1 {
		return KeyMappingHelper.registerKeyMapping(new KeyMapping("key.mocap." + name, key, CATEGORY));
		//?} elif <26.1 {
		/*return KeyBindingHelper.registerKeyBinding(new KeyMapping("key.mocap." + name, key, CATEGORY));
		*///?}
	}

	private static void onTick(Minecraft minecraft)
	{
		if (minecraft.player == null) { return; }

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
