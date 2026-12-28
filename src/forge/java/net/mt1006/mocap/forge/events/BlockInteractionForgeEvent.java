//? if >=1.20.2 {
package net.mt1006.mocap.forge.events;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.events.BlockInteractionEvent;
//? if >=1.21.8 {
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
//?} elif >=1.20.2 && <1.21.8 {
/*import net.minecraftforge.eventbus.api.SubscribeEvent;
*///?}
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;

@Mod.EventBusSubscriber(modid = MocapMod.MOD_ID)
public class BlockInteractionForgeEvent
{
	@SubscribeEvent
	public static void onBlockBreak(BlockEvent.BreakEvent event)
	{
		BlockInteractionEvent.onBlockBreak(event.getPlayer(), event.getPos(), event.getState());
	}

	@SubscribeEvent
	public static void onBlockPlace(BlockEvent.EntityPlaceEvent event)
	{
		Entity entity = event.getEntity();
		if (!(entity instanceof Player)) { return; }

		BlockInteractionEvent.onBlockPlace((Player)entity,
				event.getBlockSnapshot().getReplacedBlock(),
				event.getPlacedBlock(), event.getPos());
	}

	@SubscribeEvent
	public static void onBlockPlaceSilently(BlockEvent.EntityMultiPlaceEvent event)
	{
		Entity entity = event.getEntity();
		if (!(entity instanceof Player)) { return; }

		BlockInteractionEvent.onSilentBlockPlace((Player)entity,
				event.getBlockSnapshot().getReplacedBlock(),
				event.getPlacedBlock(), event.getPos());
	}

	@SubscribeEvent
	public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event)
	{
		Player player = event.getEntity();

		BlockInteractionEvent.onRightClickBlock(player, event.getHand(), event.getHitVec(),
				player.getMainHandItem().doesSneakBypassUse(player.level(), event.getPos(), player));
	}

	@SubscribeEvent
	public static void onContainerClose(PlayerContainerEvent.Close event)
	{
		BlockInteractionEvent.onContainerClose(event.getEntity(), event.getContainer());
	}
}

//?}