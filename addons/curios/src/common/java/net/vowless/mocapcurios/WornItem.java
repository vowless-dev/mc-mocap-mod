//? if >=1.20.2 && <1.21.1 {
/*package net.vowless.mocapcurios;

import net.minecraft.world.item.ItemStack;

/^* Item in a slot, "visible" is false if the player has hidden this slot. ^/
public record WornItem(String slot, int index, boolean cosmetic, boolean visible, ItemStack itemStack)
{
	boolean matches(WornItem other)
	{
		return index == other.index && cosmetic == other.cosmetic && visible == other.visible
				&& slot.equals(other.slot) && ItemStack.matches(itemStack, other.itemStack);
	}

	WornItem copy()
	{
		return new WornItem(slot, index, cosmetic, visible, itemStack.copy());
	}
}

*///?}