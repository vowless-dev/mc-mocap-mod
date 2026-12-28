package net.vowless.mocapcombatroll;

import net.fabricmc.api.ModInitializer;

public class MocapCombatRollFabric implements ModInitializer
{
	@Override public void onInitialize()
	{
		//? if >=1.21.1 {
		if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("combat_roll")) { return; }
		//?} elif <1.21.1 {
		/*if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("combatroll")) { return; }
		*///?}
		MocapCombatRoll.init();
	}
}
