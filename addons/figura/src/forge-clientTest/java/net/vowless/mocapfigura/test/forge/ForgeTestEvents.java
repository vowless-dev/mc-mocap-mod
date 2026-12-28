package net.vowless.mocapfigura.test.forge;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.vowless.mocapfigura.test.FiguraTest;
import net.vowless.mocapfigura.test.harness.HarnessRunner;

import java.util.List;

@Mod.EventBusSubscriber(modid = "mocap_figura", value = Dist.CLIENT)
public class ForgeTestEvents
{
	@SubscribeEvent public static void onTick(TickEvent.ClientTickEvent event)
	{
		if (event.phase == TickEvent.Phase.END) { HarnessRunner.onTick(Minecraft.getInstance(), () -> List.of(new FiguraTest())); }
	}
}
