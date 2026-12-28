package net.vowless.mocapfigura.test.forge;

import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.common.Mod;
import net.vowless.mocapfigura.test.FiguraTest;
import net.vowless.mocapfigura.test.harness.HarnessRunner;

import java.util.List;

@Mod("mocap_figura_test")
public class ForgeTestMod
{
	public ForgeTestMod()
	{
		MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) ->
		{
			if (event.phase == TickEvent.Phase.END) { HarnessRunner.onTick(Minecraft.getInstance(), () -> List.of(new FiguraTest())); }
		});
	}
}
