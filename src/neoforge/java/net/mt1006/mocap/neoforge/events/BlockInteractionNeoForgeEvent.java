package net.mt1006.mocap.neoforge.events;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.events.BlockInteractionEvent;
import net.neoforged.bus.api.SubscribeEvent;
//? if >=1.20.6 {
import net.neoforged.fml.common.EventBusSubscriber;
//?} elif <1.20.6 {
/*import net.neoforged.fml.common.Mod;
*///?}
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
//? if >=26.1 {
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
//?}

//? if >=1.20.6 {
@EventBusSubscriber(modid = MocapMod.MOD_ID)
//?} elif <1.20.6 {
/*@Mod.EventBusSubscriber(modid = MocapMod.MOD_ID)
*///?}
public class BlockInteractionNeoForgeEvent
{
	@SubscribeEvent
	//? if >=26.1 {
	public static void onBlockBreak(BreakBlockEvent event)
	//?} elif <26.1 {
	/*public static void onBlockBreak(BlockEvent.BreakEvent event)
	*///?}
	{
		//? if >=26.1 {
		if (event.getLevel().isClientSide()) { return; } // it's called on both sides
		//?}
		BlockInteractionEvent.onBlockBreak(event.getPlayer(), event.getPos(), event.getState());
	}

	@SubscribeEvent
	public static void onBlockPlace(BlockEvent.EntityPlaceEvent event)
	{
		Entity entity = event.getEntity();
		if (!(entity instanceof Player)) { return; }

		BlockInteractionEvent.onBlockPlace((Player)entity,
				//? if >=1.20.6 {
				event.getBlockSnapshot().getState(),
				//?} elif <1.20.6 {
				/*event.getBlockSnapshot().getReplacedBlock(),
				*///?}
				event.getPlacedBlock(), event.getPos());
	}

	@SubscribeEvent
	public static void onBlockPlaceSilently(BlockEvent.EntityMultiPlaceEvent event)
	{
		Entity entity = event.getEntity();
		if (!(entity instanceof Player)) { return; }

		BlockInteractionEvent.onSilentBlockPlace((Player)entity,
				//? if >=1.20.6 {
				event.getBlockSnapshot().getState(),
				//?} elif <1.20.6 {
				/*event.getBlockSnapshot().getReplacedBlock(),
				*///?}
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
