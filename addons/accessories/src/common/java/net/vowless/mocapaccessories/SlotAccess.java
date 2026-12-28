package net.vowless.mocapaccessories;

//? if <1.21.1 {
/*import io.wispforest.accessories.AccessoriesInternals;
*///?}
import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
//? if <1.20.4 {
/*import io.wispforest.accessories.endec.NbtMapCarrier;
import io.wispforest.accessories.impl.AccessoriesHolderImpl;
*///?} elif =1.20.4 {
/*import io.wispforest.accessories.impl.AccessoriesHolderImpl;
*///?} elif >=1.21.3 && <1.21.5 {
/*import io.wispforest.accessories.endec.NbtMapCarrier;
import io.wispforest.accessories.impl.AccessoriesHolderImpl;
import io.wispforest.accessories.networking.AccessoriesNetworking;
*///?}
import io.wispforest.accessories.networking.client.SyncEntireContainer;
//? if =1.21.1 || >=1.21.5 {
import net.minecraft.resources.ResourceLocation;
//?} elif <1.20.4 {
/*import io.wispforest.endec.SerializationContext;
*///?} elif =1.20.4 {
/*import net.minecraft.nbt.CompoundTag;
*///?} elif >=1.21.3 && <1.21.5 {
/*import io.wispforest.endec.SerializationContext;
import io.wispforest.owo.serialization.RegistriesAttribute;
import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
//? if <1.21.1 {
/*import java.util.UUID;
*///?}
import java.util.WeakHashMap;

/** Reads and changes slots of Accessories. */
public class SlotAccess
{
	//? if >=1.21.1 {
	private static final ResourceLocation EXTRA_SLOTS = ResourceLocation.fromNamespaceAndPath(MocapAccessories.MOD_ID, "extra_slots");
	//?} elif <1.21.1 {
	/*private static final UUID EXTRA_SLOTS = UUID.fromString("8a1c5c0e-6f0b-4b52-9d0e-3f1f6c1e7a21");
	*///?}
	private static final Set<Entity> actors = Collections.newSetFromMap(new WeakHashMap<>());

	/** Accessories doesn't tick them, so items of actors have no effects, abilities or attributes. */
	public static boolean isActor(Entity entity)
	{
		return !entity.level().isClientSide() && actors.contains(entity);
	}

	static List<WornItem> get(Player player)
	{
		List<WornItem> items = new ArrayList<>();
		AccessoriesCapability capability = AccessoriesCapability.get(player);
		if (capability == null) { return items; }

		capability.getContainers().forEach((slot, container) ->
		{
			for (int i = 0; i < container.getSize(); i++)
			{
				boolean visible = container.shouldRender(i);
				ItemStack itemStack = container.getAccessories().getItem(i);
				ItemStack cosmetic = container.getCosmeticAccessories().getItem(i);
				if (!itemStack.isEmpty()) { items.add(new WornItem(slot, i, false, visible, itemStack)); }
				if (!cosmetic.isEmpty()) { items.add(new WornItem(slot, i, true, visible, cosmetic)); }
			}
		});
		return items;
	}

	/** Also takes off everything that isn't in the list. */
	static void set(Player actor, List<WornItem> items)
	{
		AccessoriesCapability capability = AccessoriesCapability.get(actor);
		if (capability == null) { return; }
		actors.add(actor);

		Map<String, AccessoriesContainer> slots = capability.getContainers();
		slots.values().forEach(SlotAccess::clear);
		for (WornItem item : items)
		{
			AccessoriesContainer container = slots.get(item.slot()); // slots come from data packs, so it may not exist here
			if (container == null) { continue; }

			// the player could have more slots because of an item or a command
			int missing = item.index() + 1 - container.getSize();
			if (missing > 0) { addSlots(container, missing); }
			if (item.index() >= container.getSize()) { continue; }

			(item.cosmetic() ? container.getCosmeticAccessories() : container.getAccessories()).setItem(item.index(), item.itemStack());
			//? if >=1.21.5 {
			container.setShouldRender(item.index(), item.visible());
			//?} elif <1.21.5 {
			/*if (item.index() < container.renderOptions().size()) { container.renderOptions().set(item.index(), item.visible()); }
			*///?}
		}

		// players who come later get the same from Accessories
		//? if =1.21.1 || >=1.21.5 {
		if (actor instanceof ServerPlayer serverPlayer) { SyncEntireContainer.syncToAllTrackingAndSelf(serverPlayer); }
		//?} elif <1.20.4 {
		/*if (actor instanceof ServerPlayer serverPlayer) { sync(serverPlayer, capability); }
	}

	private static void sync(ServerPlayer actor, AccessoriesCapability capability)
	{
		NbtMapCarrier data = NbtMapCarrier.of();
		((AccessoriesHolderImpl)capability.getHolder()).write(data, SerializationContext.empty());
		AccessoriesInternals.getNetworkHandler().sendToTrackingAndSelf(actor, new SyncEntireContainer(actor.getId(), data));
		*///?} elif =1.20.4 {
		/*if (actor instanceof ServerPlayer serverPlayer) { sync(serverPlayer, capability); }
	}

	private static void sync(ServerPlayer actor, AccessoriesCapability capability)
	{
		CompoundTag data = new CompoundTag();
		((AccessoriesHolderImpl)capability.getHolder()).write(data);
		AccessoriesInternals.getNetworkHandler().sendToTrackingAndSelf(actor, new SyncEntireContainer(data, actor.getId()));
		*///?} elif >=1.21.3 && <1.21.5 {
		/*if (actor instanceof ServerPlayer serverPlayer) { sync(serverPlayer, capability); }
	}

	private static void sync(ServerPlayer actor, AccessoriesCapability capability)
	{
		NbtMapCarrier carrier = NbtMapCarrier.of();
		AccessoriesHolderImpl.getHolder(capability).write(carrier, SerializationContext.attributes(RegistriesAttribute.of(actor.registryAccess())));
		AccessoriesNetworking.sendToTrackingAndSelf(actor, new SyncEntireContainer(actor.getId(), carrier));
		*///?}
	}

	private static void clear(AccessoriesContainer container)
	{
		container.getAccessories().clearContent();
		container.getCosmeticAccessories().clearContent();
		//? if >=1.21.5 {
		for (int i = 0; i < container.getSize(); i++) { container.setShouldRender(i, true); }
		//?} elif <1.21.5 {
		/*Collections.fill(container.renderOptions(), true);
		*///?}
	}

	private static void addSlots(AccessoriesContainer container, int count)
	{
		AttributeModifier previous = container.getModifiers().get(EXTRA_SLOTS);
		//? if >=1.21.1 {
		double amount = count + (previous != null ? previous.amount() : 0.0);
		//?} elif <1.21.1 {
		/*double amount = count + (previous != null ? previous.getAmount() : 0.0);
		*///?}
		container.removeModifier(EXTRA_SLOTS);
		//? if >=1.21.1 {
		container.addTransientModifier(new AttributeModifier(EXTRA_SLOTS, amount, AttributeModifier.Operation.ADD_VALUE));
		//?} elif <1.21.1 {
		/*container.addTransientModifier(new AttributeModifier(EXTRA_SLOTS, MocapAccessories.MOD_ID, amount, AttributeModifier.Operation.ADDITION));
		*///?}
	}
}
