package net.mt1006.mocap.neoforge;

import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.command.commands.MocapCommand;
import net.neoforged.bus.api.SubscribeEvent;
//? if >=1.20.6 {
import net.neoforged.fml.common.EventBusSubscriber;
//?} elif <1.20.6 {
/*import net.neoforged.fml.common.Mod;
*///?}
import net.neoforged.neoforge.event.RegisterCommandsEvent;
//? if <26.3 {
/*import net.neoforged.neoforge.server.command.ConfigCommand;
*///?}

//? if >=1.20.6 {
@EventBusSubscriber(modid = MocapMod.MOD_ID)
//?} elif <1.20.6 {
/*@Mod.EventBusSubscriber(modid = MocapMod.MOD_ID)
*///?}
public class RegisterCommand
{
	@SubscribeEvent
	public static void registerCommands(RegisterCommandsEvent event)
	{
		MocapCommand.register(event.getDispatcher(), event.getBuildContext());
	//? if <26.3 {
		/*ConfigCommand.register(event.getDispatcher());
	*///?}
	}
}
