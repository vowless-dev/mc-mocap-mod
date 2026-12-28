//? if >=26.1 {
package net.vowless.mocaptrinkets;

import net.minecraft.world.item.ItemStack;

/** Item in a slot, "visible" is false if the player has hidden this slot. */
public record WornItem(String slot, int index, boolean cosmetic, boolean visible, ItemStack itemStack)
{
	private static final String COSMETIC = "#cosmetic", HIDDEN = "#hidden";

	/** Items of slots without these endings are the same as in versions without cosmetic slots. */
	static WornItem fromId(String id, int index, ItemStack itemStack)
	{
		String slot = id.contains("#") ? id.substring(0, id.indexOf('#')) : id;
		return new WornItem(slot, index, id.contains(COSMETIC), !id.contains(HIDDEN), itemStack);
	}

	String getId()
	{
		return slot + (cosmetic ? COSMETIC : "") + (visible ? "" : HIDDEN);
	}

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

//?}