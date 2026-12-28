package net.vowless.mocapbackpack;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Traveler's Backpack has different classes on every loader. */
public interface BackpackAccess
{
	ItemStack get(Player player);

	/** Also takes off the previous backpack, empty item means no backpack. */
	void set(Player player, ItemStack backpack);
}
