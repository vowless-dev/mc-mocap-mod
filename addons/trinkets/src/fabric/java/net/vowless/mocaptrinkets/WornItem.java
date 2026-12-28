//? if <26.1 {
/*package net.vowless.mocaptrinkets;

import net.minecraft.world.item.ItemStack;

/^* Item in a slot, for example "hand/ring". ^/
public record WornItem(String slot, int index, ItemStack itemStack)
{
	boolean matches(WornItem other)
	{
		return index == other.index && slot.equals(other.slot) && ItemStack.matches(itemStack, other.itemStack);
	}

	WornItem copy()
	{
		return new WornItem(slot, index, itemStack.copy());
	}
}

*///?}