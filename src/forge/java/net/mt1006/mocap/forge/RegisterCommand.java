//? if >=1.20.2 {
package net.mt1006.mocap.forge;

import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.command.commands.MocapCommand;
//? if >=1.21.8 {
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
//?} elif >=1.20.2 && <1.21.8 {
/*import net.minecraftforge.eventbus.api.SubscribeEvent;
*///?}
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.server.command.ConfigCommand;

@Mod.EventBusSubscriber(modid = MocapMod.MOD_ID)
public class RegisterCommand
{
	@SubscribeEvent
	public static void registerCommands(RegisterCommandsEvent event)
	{
		MocapCommand.register(event.getDispatcher(), event.getBuildContext());
		ConfigCommand.register(event.getDispatcher());
	}
}

//?}