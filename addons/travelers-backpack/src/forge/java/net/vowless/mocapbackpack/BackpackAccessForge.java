//? if >=1.20.2 {
/*package net.vowless.mocapbackpack;

//? if >=1.21.1 {
import com.tiviacz.travelersbackpack.capability.AttachmentUtils;
//?} elif >=1.20.2 && <1.21.1 {
/^import com.tiviacz.travelersbackpack.capability.CapabilityUtils;
^///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class BackpackAccessForge implements BackpackAccess
{
	@Override public ItemStack get(Player player)
	{
		//? if >=1.21.1 {
		return AttachmentUtils.getWearingBackpack(player);
		//?} elif >=1.20.2 && <1.21.1 {
		/^return CapabilityUtils.getWearingBackpack(player);
		^///?}
	}

	@Override public void set(Player player, ItemStack backpack)
	{
		//? if >=1.21.1 {
		AttachmentUtils.getCapability(player).ifPresent((data) ->
		//?} elif >=1.20.2 && <1.21.1 {
		/^CapabilityUtils.getCapability(player).ifPresent((data) ->
		^///?}
		{
			//? if >=1.21.1 {
			data.remove();
			if (!backpack.isEmpty()) { data.equipBackpack(backpack); }
			//?} elif >=1.20.2 && <1.21.1 {
			/^data.removeWearable();
			if (!backpack.isEmpty())
			{
				data.setWearable(backpack);
				data.setContents(backpack);
			}
			^///?}
			data.synchronise();
		//? if >=1.20.2 && <1.21.1 {
			/^data.synchroniseToOthers(player); // the other one is only for the player itself
		^///?}
		});
	}
}

*///?}