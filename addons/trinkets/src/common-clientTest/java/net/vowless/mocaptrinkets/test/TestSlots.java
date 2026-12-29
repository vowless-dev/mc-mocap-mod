package net.vowless.mocaptrinkets.test;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import eu.pb4.trinkets.api.SlotAttributes;
import eu.pb4.trinkets.api.TrinketInventory;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.TrinketSlotReference;
import eu.pb4.trinkets.api.TrinketsApi;
import eu.pb4.trinkets.api.callback.TrinketCallback;
import eu.pb4.trinkets.api.client.TrinketRenderer;
import eu.pb4.trinkets.api.client.TrinketRendererRegistry;
import eu.pb4.trinkets.impl.TrinketsConfig;
import eu.pb4.trinkets.impl.payload.ToggleVisibilityPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

/** Items and slots of Trinkets for the test. */
public class TestSlots
{
	static final String HEAD = "head/hat", BACK = "chest/back", RING = "hand/ring", SPECIAL = "chest/special";
	static final boolean COSMETICS = true;
	static final List<String> DRAWN = List.of("[head/hat0]", "[chest/back0, head/hat0]", "[head/hat0]", "[chest/back0, head/hat0]", "[chest/back0, head/hat0 cosmetic]");
	static Item CROWN, PACK;
	private static Holder<Attribute> ringCount;
	static final Map<Integer, TreeSet<String>> rendered = new ConcurrentHashMap<>();
	static volatile int actorTicks = 0, playerTicks = 0;

	/** Only possible while other things are registered. */
	static void registerAttribute()
	{
		ringCount = SlotAttributes.createAttributeForSlot(RING);
	}

	static Item create(boolean crown, Identifier id)
	{
		Item item = new TestTrinket(ResourceKey.create(Registries.ITEM, id));
		if (crown) { CROWN = item; }
		else { PACK = item; }
		return item;
	}

	static void setup()
	{
		// both are off by default
		TrinketsConfig.instance.gameplay.cosmeticSlots = true;
		TrinketsConfig.instance.gameplay.equipmentHiding = true;
		TrinketRenderer renderer = (stack, slot, model, poses, buffers, light, state, limbAngle, limbDistance) ->
		{
			if (!(state instanceof AvatarRenderState player)) { return; }
			rendered.computeIfAbsent(player.id, (id) -> new TreeSet<>()).add(slot.slotType().getId() + slot.index() + (slot.cosmetic() ? " cosmetic" : ""));
			draw(stack.getItem() == CROWN, poses, buffers, light);
		};
		TrinketRendererRegistry.registerRenderer(CROWN, renderer);
		TrinketRendererRegistry.registerRenderer(PACK, renderer);
	}

	static Map<String, ItemStack> worn(Player player)
	{
		Map<String, ItemStack> map = new TreeMap<>();
		TrinketsApi.getAttachment(player).getInventories().forEach((slot, inventory) ->
		{
			for (int i = 0; i < inventory.getContainerSize(); i++)
			{
				String hidden = inventory.isVisible(i) ? "" : " hidden";
				if (!inventory.getItem(i).isEmpty()) { map.put(slot + i + hidden, inventory.getItem(i)); }
				if (!inventory.getCosmeticItem(i).isEmpty()) { map.put(slot + i + " cosmetic" + hidden, inventory.getCosmeticItem(i)); }
			}
		});
		return map;
	}

	static boolean hasSlot(Player player, String slot)
	{
		return TrinketsApi.getAttachment(player).getInventory(slot) != null;
	}

	static void put(ServerPlayer player, String slot, int index, boolean cosmetic, ItemStack stack)
	{
		TrinketInventory inventory = TrinketsApi.getAttachment(player).getInventory(slot);
		if (cosmetic) { inventory.setCosmeticItem(index, stack); }
		else { inventory.setItem(index, stack); }
	}

	/** Like clicking the button in the inventory. */
	private static final Map<String, Boolean> sentVisible = new java.util.HashMap<>();

	static void toggleFromClient(String slot, int index)
	{
		// the last state sent, Trinkets doesn't always tell the client its own visibility
		boolean visible = !sentVisible.getOrDefault(slot + index, true);
		sentVisible.put(slot + index, visible);
		Minecraft.getInstance().player.connection.send(new ServerboundCustomPayloadPacket(new ToggleVisibilityPayload(new TrinketSlotReference(slot, index), visible)));
	}

	static Map<String, String> dataPack()
	{
		return Map.of("data/trinkets/slots/chest/special.json", "{ \"icon\": \"trinkets:gui/slots/ring\" }",
				"data/trinkets/entities/special.json", "{ \"entities\": [\"player\"], \"slots\": [\"chest/special\"] }");
	}

	/** Gives health and two more rings. */
	static class TestTrinket extends Item implements TrinketCallback
	{
		TestTrinket(ResourceKey<Item> key) { super(new Item.Properties().stacksTo(1).setId(key)); }

		@Override public void tick(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity)
		{
			if (entity.level().isClientSide()) { return; }
			if (entity.getClass() == ServerPlayer.class) { playerTicks++; }
			else { actorTicks++; }
		}

		@Override public void forEachTrinketModifier(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity, Identifier id, BiConsumer<Holder<Attribute>, AttributeModifier> modifiers)
		{
			if (this != CROWN) { return; }
			modifiers.accept(Attributes.MAX_HEALTH, new AttributeModifier(id, 4.0, AttributeModifier.Operation.ADD_VALUE));
			modifiers.accept(ringCount, new AttributeModifier(id, 2.0, AttributeModifier.Operation.ADD_VALUE));
		}
	}

	/** Gold on the head, diamond on the back. */
	static void draw(boolean crown, PoseStack poses, SubmitNodeCollector buffers, int light)
	{
		poses.pushPose();
		poses.translate(0.0f, crown ? -0.75f : 0.3f, crown ? 0.0f : 0.35f);
		//? if >=26.3 {
		poses.rotateDegrees(Axis.XP, 180.0f);
		//?} elif <26.3 {
		/*poses.mulPose(Axis.XP.rotationDegrees(180.0f));
		*///?}
		poses.scale(0.8f, 0.8f, 0.8f);
		ItemStackRenderState item = new ItemStackRenderState();
		Minecraft.getInstance().getItemModelResolver().updateForTopItem(item, new ItemStack(crown ? Items.GOLD_BLOCK : Items.DIAMOND_BLOCK), ItemDisplayContext.FIXED,
				Minecraft.getInstance().level, null, 0);
		item.submit(poses, buffers, light, OverlayTexture.NO_OVERLAY, 0);
		poses.popPose();
	}
}
