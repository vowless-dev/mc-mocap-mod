package net.vowless.mocapessential.test.neoforge;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.vowless.mocapessential.test.EssentialTest;
import net.vowless.mocapessential.test.harness.HarnessRunner;

import java.util.List;

@Mod(value = "mocap_essential_test", dist = Dist.CLIENT)
public class NeoForgeTestMod
{
	public NeoForgeTestMod()
	{
		NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> HarnessRunner.onTick(Minecraft.getInstance(), () -> List.of(new EssentialTest())));
	}
}
