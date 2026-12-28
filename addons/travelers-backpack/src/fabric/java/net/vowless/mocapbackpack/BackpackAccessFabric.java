package net.vowless.mocapbackpack;

//? if >=1.21.11 {
import com.tiviacz.travelersbackpack.attachment.AttachmentUtils;
//?} elif <1.20.2 || (>=1.21.1 && <1.21.11) {
/*import com.tiviacz.travelersbackpack.component.ComponentUtils;
*///?} elif >=1.20.2 && <1.21.1 {
/*import com.tiviacz.travelersbackpack.component.ComponentUtils;
import com.tiviacz.travelersbackpack.component.ITravelersBackpackComponent;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class BackpackAccessFabric implements BackpackAccess
{
	@Override public ItemStack get(Player player)
	{
		//? if >=1.21.11 {
		return AttachmentUtils.getWearingBackpack(player);
		//?} elif <1.21.11 {
		/*return ComponentUtils.getWearingBackpack(player);
		*///?}
	}

	@Override public void set(Player player, ItemStack backpack)
	{
		//? if >=1.21.11 {
		AttachmentUtils.getAttachment(player).ifPresent((data) ->
		//?} elif <1.20.2 {
		/*ComponentUtils.getComponentOptional(player).ifPresent((data) ->
		*///?} elif >=1.20.2 && <1.21.1 {
		/*ITravelersBackpackComponent data = ComponentUtils.getComponent(player);
		data.removeWearable();
		if (!backpack.isEmpty())
		*///?} elif >=1.21.1 && <1.21.11 {
		/*ComponentUtils.getComponent(player).ifPresent((data) ->
		*///?}
		{
			//? if >=1.21.11 {
			data.remove(player);
			if (!backpack.isEmpty()) { data.equipBackpack(backpack, player); }
			data.synchronise(player);
		});
			//?} elif <1.20.2 || (>=1.21.1 && <1.21.11) {
			/*data.remove();
			if (!backpack.isEmpty()) { data.equipBackpack(backpack); }
			data.synchronise();
		});
			*///?} elif >=1.20.2 && <1.21.1 {
			/*data.setWearable(backpack);
			data.setContents(backpack);
		}
		data.sync();
			*///?}
	}
}
