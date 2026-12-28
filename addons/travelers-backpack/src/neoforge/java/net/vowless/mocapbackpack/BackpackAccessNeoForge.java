package net.vowless.mocapbackpack;

//? if >=26.1 {
import com.tiviacz.travelersbackpack.attachment.AttachmentUtils;
//?} elif <26.1 {
/*import com.tiviacz.travelersbackpack.capability.AttachmentUtils;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class BackpackAccessNeoForge implements BackpackAccess
{
	@Override public ItemStack get(Player player)
	{
		return AttachmentUtils.getWearingBackpack(player);
	}

	@Override public void set(Player player, ItemStack backpack)
	{
		AttachmentUtils.getAttachment(player).ifPresent((data) ->
		{
			//? if >=1.21.1 {
			data.remove();
			if (!backpack.isEmpty()) { data.equipBackpack(backpack); }
			//?} elif <1.21.1 {
			/*data.removeWearable();
			if (!backpack.isEmpty())
			{
				data.setWearable(backpack);
				data.setContents(backpack);
			}
			*///?}
			data.synchronise();
		});
	}
}
