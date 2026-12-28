//? if <1.20.2 {
/*package net.vowless.mocapbackpack;

import com.tiviacz.travelersbackpack.capability.CapabilityUtils;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class BackpackAccessNeoForge implements BackpackAccess
{
	@Override public ItemStack get(Player player)
	{
		return CapabilityUtils.getWearingBackpack(player);
	}

	@Override public void set(Player player, ItemStack backpack)
	{
		CapabilityUtils.getCapability(player).ifPresent((data) ->
		{
			data.remove();
			if (!backpack.isEmpty()) { data.equipBackpack(backpack); }
			data.synchronise();
		});
	}
}

*///?}