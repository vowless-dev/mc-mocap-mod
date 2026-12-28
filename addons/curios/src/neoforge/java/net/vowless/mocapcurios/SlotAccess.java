package net.vowless.mocapcurios;

import net.minecraft.core.NonNullList;
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} elif =1.20.4 {
/*import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
*///?} elif >=1.21.1 && <1.21.11 {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;
//? if >=26.3 {
import top.theillusivec4.curios.common.inventory.CurioStacksHandler;
//?} elif <1.20.4 {
/*import top.theillusivec4.curios.common.network.NetworkHandler;
*///?}
import top.theillusivec4.curios.common.network.server.sync.SPacketSyncCurios;
import top.theillusivec4.curios.common.network.server.sync.SPacketSyncStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
//? if <1.21.1 {
/*import java.util.UUID;
*///?}
import java.util.WeakHashMap;

/** Reads and changes slots of Curios. */
public class SlotAccess
{
	//? if >=1.21.11 {
	private static final Identifier EXTRA_SLOTS = Identifier.fromNamespaceAndPath(MocapCurios.MOD_ID, "extra_slots");
	//?} elif <1.21.1 {
	/*private static final UUID EXTRA_SLOTS = UUID.fromString("8a1c5c0e-6f0b-4b52-9d0e-3f1f6c1e7a21");
	*///?} elif >=1.21.1 && <1.21.11 {
	/*private static final ResourceLocation EXTRA_SLOTS = ResourceLocation.fromNamespaceAndPath(MocapCurios.MOD_ID, "extra_slots");
	*///?}
	private static final Set<Entity> actors = Collections.newSetFromMap(new WeakHashMap<>());

	/** Curios doesn't tick them, so items of actors have no effects, abilities or attributes. */
	public static boolean isActor(Entity entity)
	{
		return !entity.level().isClientSide() && actors.contains(entity);
	}

	static List<WornItem> get(Player player)
	{
		List<WornItem> items = new ArrayList<>();
		CuriosApi.getCuriosInventory(player).ifPresent((inventory) -> inventory.getCurios().forEach((slot, handler) ->
		{
			for (int i = 0; i < handler.getSlots(); i++)
			{
				boolean visible = isVisible(handler, i);
				ItemStack itemStack = handler.getStacks().getStackInSlot(i);
				ItemStack cosmetic = handler.getCosmeticStacks().getStackInSlot(i);
				if (!itemStack.isEmpty()) { items.add(new WornItem(slot, i, false, visible, itemStack)); }
				if (!cosmetic.isEmpty()) { items.add(new WornItem(slot, i, true, visible, cosmetic)); }
			}
		}));
		return items;
	}

	/** Also takes off everything that isn't in the list. */
	static void set(Player actor, List<WornItem> items)
	{
		ICuriosItemHandler inventory = CuriosApi.getCuriosInventory(actor).orElse(null);
		if (inventory == null) { return; }
		//? if >=26.3 {
		if (actors.add(actor)) { createSlots(inventory); }
		//?} elif <1.21.8 {
		/*actors.add(actor);
		*///?} elif >=1.21.8 && <26.3 {
		/*if (actors.add(actor)) { inventory.loadDatapacks(); } // players only get their slots when they join
		*///?}

		Map<String, ICurioStacksHandler> slots = inventory.getCurios();
		slots.values().forEach(SlotAccess::clear);
		for (WornItem item : items)
		{
			ICurioStacksHandler handler = slots.get(item.slot()); // slots come from data packs, so it may not exist here
			if (handler == null) { continue; }

			// the player could have more slots because of an item or a command
			int missing = item.index() + 1 - handler.getSlots();
			if (missing > 0) { addSlots(handler, missing); }
			if (item.index() >= handler.getSlots()) { continue; }

			(item.cosmetic() ? handler.getCosmeticStacks() : handler.getStacks()).setStackInSlot(item.index(), item.itemStack());
			if (item.index() < handler.getRenders().size()) { handler.getRenders().set(item.index(), item.visible()); }
		}

		// players who come later get the same from Curios
		//? if >=1.20.6 {
		PacketDistributor.sendToPlayersTrackingEntity(actor, new SPacketSyncCurios(actor.getId(), slots));
		//?} elif <1.20.6 {
		/*send(actor, new SPacketSyncCurios(actor.getId(), slots));
		*///?}
		items.forEach((item) -> syncExtraData(actor, slots, item));
	//? if >=26.3 {
	}

	/** Players only get their slots when they join. The number of slots can't be changed before Curios knows that they are loaded. */
	private static void createSlots(ICuriosItemHandler inventory)
	{
		inventory.loadDatapacks();
		inventory.getCurios().values().forEach((handler) -> { if (handler instanceof CurioStacksHandler slots) { slots.setDataLoaded(); } });
	}

	//?} elif <1.20.4 {
	/*}

	private static void send(Player actor, Object packet)
	{
		NetworkHandler.INSTANCE.send(PacketDistributor.TRACKING_ENTITY.with(() -> actor), packet);
	}

	*///?} elif =1.20.4 {
	/*}

	private static void send(Player actor, CustomPacketPayload packet)
	{
		PacketDistributor.TRACKING_ENTITY.with(actor).send(packet);
	}

	*///?} elif >=1.20.6 && <26.3 {
	/*}

	*///?}
	private static boolean isVisible(ICurioStacksHandler handler, int index)
	{
		NonNullList<Boolean> renders = handler.getRenders();
		return index >= renders.size() || renders.get(index);
	}

	private static void clear(ICurioStacksHandler handler)
	{
		for (IDynamicStackHandler stacks : List.of(handler.getStacks(), handler.getCosmeticStacks()))
		{
			for (int i = 0; i < stacks.getSlots(); i++) { stacks.setStackInSlot(i, ItemStack.EMPTY); }
		}
		Collections.fill(handler.getRenders(), true);
	}

	private static void addSlots(ICurioStacksHandler handler, int count)
	{
		AttributeModifier previous = handler.getModifiers().get(EXTRA_SLOTS);
		//? if >=1.20.6 {
		double amount = count + (previous != null ? previous.amount() : 0.0);
		//?} elif <1.20.6 {
		/*double amount = count + (previous != null ? previous.getAmount() : 0.0);
		*///?}
		handler.removeModifier(EXTRA_SLOTS);
		//? if >=1.21.1 {
		handler.addTransientModifier(new AttributeModifier(EXTRA_SLOTS, amount, AttributeModifier.Operation.ADD_VALUE));
		//?} elif <1.20.6 {
		/*handler.addTransientModifier(new AttributeModifier(EXTRA_SLOTS, MocapCurios.MOD_ID, amount, AttributeModifier.Operation.ADDITION));
		*///?} elif =1.20.6 {
		/*handler.addTransientModifier(new AttributeModifier(EXTRA_SLOTS, MocapCurios.MOD_ID, amount, AttributeModifier.Operation.ADD_VALUE));
		*///?}
		handler.update();
	}

	/** Some items have data that isn't in the item itself, Curios sends it only when they change. */
	private static void syncExtraData(Player actor, Map<String, ICurioStacksHandler> slots, WornItem item)
	{
		if (!slots.containsKey(item.slot())) { return; }
		SlotContext slot = new SlotContext(item.slot(), actor, item.index(), item.cosmetic(), item.visible());
		CuriosApi.getCurio(item.itemStack()).filter((curio) -> curio.canSync(slot)).ifPresent((curio) ->
		{
			var type = item.cosmetic() ? SPacketSyncStack.HandlerType.COSMETIC : SPacketSyncStack.HandlerType.EQUIPMENT;
			//? if >=1.20.6 {
			PacketDistributor.sendToPlayersTrackingEntity(actor, new SPacketSyncStack(actor.getId(), item.slot(), item.index(),
					item.itemStack(), type.ordinal(), curio.writeSyncData(slot)));
			//?} elif <1.20.4 {
			/*send(actor, new SPacketSyncStack(actor.getId(), item.slot(), item.index(),
					item.itemStack(), type, curio.writeSyncData(slot)));
			*///?} elif =1.20.4 {
			/*send(actor, new SPacketSyncStack(actor.getId(), item.slot(), item.index(),
					item.itemStack(), type.ordinal(), curio.writeSyncData(slot)));
			*///?}
		});
	}
}
