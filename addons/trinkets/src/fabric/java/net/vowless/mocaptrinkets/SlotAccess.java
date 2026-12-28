//? if <26.1 {
/*package net.vowless.mocaptrinkets;

//? if <1.21.1 {
/^import dev.emi.trinkets.api.SlotType;
^///?}
import dev.emi.trinkets.api.TrinketComponent;
import dev.emi.trinkets.api.TrinketInventory;
import dev.emi.trinkets.api.TrinketsApi;
//? if =1.21.11 {
import net.minecraft.resources.Identifier;
//?} elif >=1.21.1 && <1.21.11 {
/^import net.minecraft.resources.ResourceLocation;
^///?}
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
//? if <1.20.6 || (>=1.21.1 && <26.1) {
import net.minecraft.world.item.ItemStack;
//?}
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
//? if <1.21.1 {
/^import java.util.UUID;
^///?}

/^* Reads and changes slots of Trinkets. Actors aren't ticked by it, so their items have no effects, abilities or attributes. ^/
public class SlotAccess
{
	//? if =1.21.11 {
	private static final Identifier EXTRA_SLOTS = Identifier.fromNamespaceAndPath(MocapTrinkets.MOD_ID, "extra_slots");
	//?} elif <1.21.1 {
	/^private static final UUID EXTRA_SLOTS = UUID.fromString("8a1c5c0e-6f0b-4b52-9d0e-3f1f6c1e7a21");
	^///?} elif >=1.21.1 && <1.21.11 {
	/^private static final ResourceLocation EXTRA_SLOTS = ResourceLocation.fromNamespaceAndPath(MocapTrinkets.MOD_ID, "extra_slots");
	^///?}

	static List<WornItem> get(Player player)
	{
		List<WornItem> items = new ArrayList<>();
		TrinketsApi.getTrinketComponent(player).ifPresent((component) -> component.forEach((slot, itemStack) ->
		{
			//? if >=1.21.1 && <26.1 {
			if (!itemStack.isEmpty()) { items.add(new WornItem(slot.inventory().getSlotType().getId(), slot.index(), itemStack)); }
			//?} elif <1.21.1 {
			/^SlotType type = slot.inventory().getSlotType();
			if (!itemStack.isEmpty()) { items.add(new WornItem(type.getGroup() + "/" + type.getName(), slot.index(), itemStack)); }
			^///?}
		}));
		return items;
	}

	/^* Also takes off everything that isn't in the list. ^/
	static void set(Player actor, List<WornItem> items)
	{
		TrinketComponent component = TrinketsApi.getTrinketComponent(actor).orElse(null);
		if (component == null) { return; }

		component.getInventory().values().forEach((group) -> group.values().forEach(TrinketInventory::clearContent));
		for (WornItem item : items)
		{
			TrinketInventory inventory = getInventory(component, item.slot());
			if (inventory == null) { continue; }

			// the player could have more slots because of an item or a command
			int missing = item.index() + 1 - inventory.getContainerSize();
			if (missing > 0) { addSlots(inventory, missing); }
			if (item.index() < inventory.getContainerSize()) { inventory.setItem(item.index(), item.itemStack()); }
		}

		// Trinkets would do this when the actor is ticked. Players who come later get the same from it
		TrinketsApi.TRINKET_COMPONENT.sync(actor);
	}

	/^* Slots come from data packs, so it's null if this world doesn't have it. ^/
	private static @Nullable TrinketInventory getInventory(TrinketComponent component, String slot)
	{
		int separator = slot.indexOf('/');
		Map<String, TrinketInventory> group = separator != -1 ? component.getInventory().get(slot.substring(0, separator)) : null;
		return group != null ? group.get(slot.substring(separator + 1)) : null;
	}

	private static void addSlots(TrinketInventory inventory, int count)
	{
		AttributeModifier previous = inventory.getModifiers().get(EXTRA_SLOTS);
		//? if >=1.20.6 && <26.1 {
		double amount = count + (previous != null ? previous.amount() : 0.0);
		//?} elif <1.20.6 {
		/^double amount = count + (previous != null ? previous.getAmount() : 0.0);
		^///?}
		inventory.removeModifier(EXTRA_SLOTS);
		//? if >=1.21.1 && <26.1 {
		inventory.addModifier(new AttributeModifier(EXTRA_SLOTS, amount, AttributeModifier.Operation.ADD_VALUE));
		//?} elif <1.20.6 {
		/^inventory.addModifier(new AttributeModifier(EXTRA_SLOTS, MocapTrinkets.MOD_ID, amount, AttributeModifier.Operation.ADDITION));
		^///?} elif =1.20.6 {
		/^inventory.addModifier(new AttributeModifier(EXTRA_SLOTS, MocapTrinkets.MOD_ID, amount, AttributeModifier.Operation.ADD_VALUE));
		^///?}
	}
}

*///?}