package net.vowless.mocapfigura.test.neoforge;

import net.minecraft.client.Minecraft;
//? if >=1.20.6 {
import net.neoforged.api.distmarker.Dist;
//?}
import net.neoforged.fml.common.Mod;
//? if >=1.20.6 {
import net.neoforged.neoforge.client.event.ClientTickEvent;
//?}
import net.neoforged.neoforge.common.NeoForge;
//? if <1.20.6 {
/*import net.neoforged.neoforge.event.TickEvent;
*///?}
import net.vowless.mocapfigura.test.FiguraTest;
import net.vowless.mocapfigura.test.harness.HarnessRunner;

import java.util.List;

//? if >=1.20.6 {
@Mod(value = "mocap_figura_test", dist = Dist.CLIENT)
//?} elif <1.20.6 {
/*@Mod("mocap_figura_test")
*///?}
public class NeoForgeTestMod
{
	public NeoForgeTestMod()
	{
		//? if >=1.20.6 {
		NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> HarnessRunner.onTick(Minecraft.getInstance(), () -> List.of(new FiguraTest())));
		//?} elif <1.20.6 {
		/*NeoForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) ->
		{
			if (event.phase == TickEvent.Phase.END) { HarnessRunner.onTick(Minecraft.getInstance(), () -> List.of(new FiguraTest())); }
		});
		*///?}
	}
}
