//? if >=26.1 {
package net.vowless.mocaptrinkets;

import eu.pb4.trinkets.api.TrinketAttachment;
import eu.pb4.trinkets.api.TrinketInventory;
import eu.pb4.trinkets.api.TrinketSlotReference;
import eu.pb4.trinkets.api.TrinketsApi;
import eu.pb4.trinkets.impl.TrinketInventoryImpl;
import eu.pb4.trinkets.impl.payload.SyncInventoryPayload;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/** Reads and changes slots of Trinkets. Actors aren't ticked by it, so their items have no effects, abilities or attributes. */
public class SlotAccess
{
	private static final Identifier EXTRA_SLOTS = Identifier.fromNamespaceAndPath(MocapTrinkets.MOD_ID, "extra_slots");
	private static final Set<Entity> actors = Collections.newSetFromMap(new WeakHashMap<>());

	static List<WornItem> get(Player player)
	{
		List<WornItem> items = new ArrayList<>();
		TrinketsApi.getAttachment(player).getInventories().forEach((slot, inventory) ->
		{
			for (int i = 0; i < inventory.getContainerSize(); i++)
			{
				boolean visible = inventory.isVisible(i);
				ItemStack itemStack = inventory.getItem(i), cosmetic = inventory.getCosmeticItem(i);
				if (!itemStack.isEmpty()) { items.add(new WornItem(slot, i, false, visible, itemStack)); }
				if (!cosmetic.isEmpty()) { items.add(new WornItem(slot, i, true, visible, cosmetic)); }
			}
		});
		return items;
	}

	/** Also takes off everything that isn't in the list. */
	static void set(Player actor, List<WornItem> items)
	{
		TrinketAttachment attachment = TrinketsApi.getAttachment(actor);
		actors.add(actor);

		attachment.getInventories().values().forEach(SlotAccess::clear);
		for (WornItem item : items)
		{
			TrinketInventory inventory = attachment.getInventory(item.slot()); // slots come from data packs, so it may not exist here
			if (inventory == null) { continue; }

			// the player could have more slots because of an item or a command
			int missing = item.index() + 1 - inventory.getContainerSize();
			if (missing > 0) { addSlots(inventory, missing); }
			if (item.index() >= inventory.getContainerSize()) { continue; }

			if (item.cosmetic()) { inventory.setCosmeticItem(item.index(), item.itemStack()); }
			else { inventory.setItem(item.index(), item.itemStack()); }
			setVisible(inventory, item.index(), item.visible());
		}

		// Trinkets would do this when the actor is ticked
		if (actor.level() instanceof ServerLevel level) { level.getChunkSource().sendToTrackingPlayers(actor, createPacket(actor, attachment)); }
	}

	public static void sendToNewPlayer(Entity entity, ServerPlayer player)
	{
		if (entity instanceof Player actor && actors.contains(actor)) { player.connection.send(createPacket(actor, TrinketsApi.getAttachment(actor))); }
	}

	private static ClientboundCustomPayloadPacket createPacket(Player actor, TrinketAttachment attachment)
	{
		Map<TrinketSlotReference, ItemStack> items = new HashMap<>();
		Map<String, Integer> sizes = new HashMap<>();
		Map<String, BitSet> hidden = new HashMap<>();
		attachment.getInventories().forEach((slot, inventory) ->
		{
			BitSet hiddenSlots = new BitSet();
			for (int i = 0; i < inventory.getContainerSize(); i++)
			{
				items.put(new TrinketSlotReference(slot, i), inventory.getItem(i).copy());
				if (inventory.hasCosmeticItems()) { items.put(new TrinketSlotReference(slot, i, true), inventory.getCosmeticItem(i).copy()); }
				hiddenSlots.set(i, !inventory.isVisible(i));
			}
			sizes.put(slot, inventory.getContainerSize());
			hidden.put(slot, hiddenSlots);
		});
		return new ClientboundCustomPayloadPacket(new SyncInventoryPayload(actor.getId(), items, sizes, hidden));
	}

	private static void clear(TrinketInventory inventory)
	{
		for (int i = 0; i < inventory.getContainerSize(); i++)
		{
			inventory.setItem(i, ItemStack.EMPTY);
			inventory.setCosmeticItem(i, ItemStack.EMPTY);
			setVisible(inventory, i, true);
		}
	}

	private static void setVisible(TrinketInventory inventory, int index, boolean visible)
	{
		if (inventory instanceof TrinketInventoryImpl implementation) { implementation.setVisible(index, visible); }
	}

	private static void addSlots(TrinketInventory inventory, int count)
	{
		AttributeModifier previous = inventory.getSlotCountModifier(EXTRA_SLOTS);
		double amount = count + (previous != null ? previous.amount() : 0.0);
		inventory.removeSlotCountModifier(EXTRA_SLOTS);
		inventory.addSlotCountModifier(new AttributeModifier(EXTRA_SLOTS, amount, AttributeModifier.Operation.ADD_VALUE));
	}
}

//?}