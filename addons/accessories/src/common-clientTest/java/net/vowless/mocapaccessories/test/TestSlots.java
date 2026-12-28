package net.vowless.mocapaccessories.test;

//? if =1.20.4 {
/*import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
*///?}
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
//? if <1.21.1 {
/*import io.wispforest.accessories.AccessoriesInternals;
*///?}
import io.wispforest.accessories.api.AccessoriesCapability;
//? if >=1.21.10 {
import io.wispforest.accessories.api.core.AccessoryItem;
import io.wispforest.accessories.api.attributes.AccessoryAttributeBuilder;
import io.wispforest.accessories.api.attributes.SlotAttribute;
import io.wispforest.accessories.api.client.AccessoriesRenderStateKeys;
//?} elif <1.20.4 || (>=1.21.1 && <1.21.5) {
/*import io.wispforest.accessories.api.AccessoryItem;
import io.wispforest.accessories.api.attributes.AccessoryAttributeBuilder;
import io.wispforest.accessories.api.attributes.SlotAttribute;
*///?} elif =1.20.4 {
/*import io.wispforest.accessories.api.AccessoryItem;
import io.wispforest.accessories.api.slot.SlotAttribute;
*///?} elif >=1.21.5 && <1.21.10 {
/*import io.wispforest.accessories.api.core.AccessoryItem;
import io.wispforest.accessories.api.attributes.AccessoryAttributeBuilder;
import io.wispforest.accessories.api.attributes.SlotAttribute;
*///?}
import io.wispforest.accessories.api.client.AccessoriesRendererRegistry;
//? if >=1.21.10 {
import io.wispforest.accessories.api.client.AccessoryRenderState;
import io.wispforest.accessories.api.client.renderers.AccessoryRenderer;
import io.wispforest.accessories.api.slot.SlotPath;
//?} elif <1.21.5 {
/*import io.wispforest.accessories.api.client.AccessoryRenderer;
*///?} elif >=1.21.5 && <1.21.10 {
/*import io.wispforest.accessories.api.client.renderers.AccessoryRenderer;
import io.wispforest.accessories.api.slot.SlotPath;
*///?}
import io.wispforest.accessories.api.slot.SlotReference;
import io.wispforest.accessories.data.SlotTypeLoader;
//? if =1.21.1 || >=1.21.10 {
import io.wispforest.accessories.networking.AccessoriesNetworking;
//?} elif >=1.21.3 && <1.21.5 {
/*import io.wispforest.accessories.impl.AccessoriesHolderImpl;
import io.wispforest.accessories.networking.AccessoriesNetworking;
*///?} elif >=1.21.5 && <1.21.10 {
/*import io.wispforest.accessories.impl.core.AccessoriesHolderImpl;
import io.wispforest.accessories.networking.AccessoriesNetworking;
*///?}
import io.wispforest.accessories.networking.server.SyncCosmeticToggle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
//? if >=1.21.10 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
//?} elif <1.21.3 {
/*import net.minecraft.client.renderer.MultiBufferSource;
*///?} elif >=1.21.3 && <1.21.5 {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
*///?} elif >=1.21.5 && <1.21.10 {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
*///?}
import net.minecraft.client.renderer.texture.OverlayTexture;
//? if >=1.21.3 {
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
//?} elif <1.20.4 || =1.21.1 {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.server.level.ServerPlayer;
//? if <1.20.4 || =1.21.1 {
/*import net.minecraft.world.entity.LivingEntity;
*///?} elif =1.20.4 {
/*import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
*///?}
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

//? if >=1.21.3 && <1.21.10 {
/*import java.lang.reflect.Field;
*///?}
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
//? if =1.20.4 {
/*import java.util.UUID;
*///?}
import java.util.concurrent.ConcurrentHashMap;

/** Items and slots of Accessories for the test. */
public class TestSlots
{
	static final String HEAD = "hat", BACK = "back", RING = "ring", SPECIAL = "special";
	static final boolean COSMETICS = true;
	static final List<String> DRAWN = List.of("[hat0]", "[back0, hat0]", "[hat0]", "[back0, hat0]", "[back0, hat0 cosmetic]");
	static Item CROWN, PACK;
	static final Map<Integer, TreeSet<String>> rendered = new ConcurrentHashMap<>();
	static volatile int actorTicks = 0, playerTicks = 0;

	//? if >=1.21.3 {
	static Item create(boolean crown, ResourceLocation id)
	//?} elif <1.21.3 {
	/*static Item create(boolean crown)
	*///?}
	{
		//? if >=1.21.3 {
		Item item = new TestAccessory(id);
		//?} elif <1.21.3 {
		/*Item item = new TestAccessory();
		*///?}
		if (crown) { CROWN = item; }
		else { PACK = item; }
		return item;
	}

	static void registerRenderers()
	{
		AccessoriesRendererRegistry.registerRenderer(CROWN, BlockRenderer::new);
		AccessoriesRendererRegistry.registerRenderer(PACK, BlockRenderer::new);
	}

	static Map<String, ItemStack> worn(Player player)
	{
		Map<String, ItemStack> map = new TreeMap<>();
		AccessoriesCapability.get(player).getContainers().forEach((slot, container) ->
		{
			for (int i = 0; i < container.getSize(); i++)
			{
				String hidden = container.shouldRender(i) ? "" : " hidden";
				ItemStack stack = container.getAccessories().getItem(i), cosmetic = container.getCosmeticAccessories().getItem(i);
				if (!stack.isEmpty()) { map.put(slot + i + hidden, stack); }
				if (!cosmetic.isEmpty()) { map.put(slot + i + " cosmetic" + hidden, cosmetic); }
			}
		});
		return map;
	}

	static boolean hasSlot(Player player, String slot)
	{
		return SlotTypeLoader.getSlotType(player.level(), slot) != null;
	}

	//? if =1.20.4 {
	/*/^* This version of Accessories only adds slots from new data packs when the player joins. ^/
	static void updateSlots(ServerPlayer player)
	{
		AccessoriesCapability.get(player).reset(false);
	}

	*///?}
	static void put(ServerPlayer player, String slot, int index, boolean cosmetic, ItemStack stack)
	{
		var container = AccessoriesCapability.get(player).getContainers().get(slot);
		(cosmetic ? container.getCosmeticAccessories() : container.getAccessories()).setItem(index, stack);
	}

	/** Like clicking the button in the inventory. */
	static void toggleFromClient(String slot, int index)
	{
		//? if >=1.21.1 {
		AccessoriesNetworking.sendToServer(new SyncCosmeticToggle(null, slot, index));
		//?} elif <1.20.4 {
		/*AccessoriesInternals.getNetworkHandler().sendToServer(new SyncCosmeticToggle(null, slot, index));
		*///?} elif =1.20.4 {
		/*AccessoriesInternals.getNetworkHandler().sendToServer(new SyncCosmeticToggle(SlotTypeLoader.getSlotType(Minecraft.getInstance().level, slot), index));
	}

	/^* This version of Accessories crashes if a slot of a player is removed from the data packs, even if it's empty. ^/
	static void forgetSlot(Player player, String slot)
	{
		AccessoriesCapability.get(player).getContainers().remove(slot);
		*///?}
	}

	//? if >=1.21.3 && <1.21.10 {
	/*/^* This version of Accessories crashes if a slot of a player is removed from the data packs, even if it's empty. ^/
	static void forgetSlot(Player player, String slot)
	{
		try
		{
			Field field = AccessoriesHolderImpl.class.getDeclaredField("slotContainers");
			field.setAccessible(true);
			((Map<?, ?>)field.get(AccessoriesHolderImpl.getHolder(player))).remove(slot);
		}
		catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
	}

	*///?}
	static Map<String, String> dataPack()
	{
		return Map.of("data/accessories/accessories/slot/special.json", "{ \"amount\": 1, \"operation\": \"set\" }",
				"data/accessories/accessories/entity/special.json", "{ \"entities\": [\"minecraft:player\"], \"slots\": [\"special\"] }");
	}

	/** Gives health and two more rings. */
	static class TestAccessory extends AccessoryItem
	{
		//? if >=1.21.3 {
		TestAccessory(ResourceLocation id) { super(new Item.Properties().stacksTo(1).setId(ResourceKey.create(Registries.ITEM, id))); }
		//?} elif <1.21.3 {
		/*TestAccessory() { super(new Item.Properties().stacksTo(1)); }
		*///?}

		@Override public void tick(ItemStack stack, SlotReference slot)
		{
			if (slot.entity().level().isClientSide()) { return; }
			if (slot.entity().getClass() == ServerPlayer.class) { playerTicks++; }
			else { actorTicks++; }
		}

		//? if <1.20.4 || >=1.21.1 {
		@Override public void getDynamicModifiers(ItemStack stack, SlotReference slot, AccessoryAttributeBuilder builder)
		//?} elif =1.20.4 {
		/*@Override public Multimap<Attribute, AttributeModifier> getModifiers(ItemStack stack, SlotReference slot, UUID id)
		*///?}
		{
			//? if >=1.21.1 {
			if (this != CROWN) { return; }
			ResourceLocation id = ResourceLocation.parse("mocap_accessories_test:crown");
			builder.addStackable(Attributes.MAX_HEALTH, id, 4.0, AttributeModifier.Operation.ADD_VALUE);
			builder.addStackable(SlotAttribute.getAttributeHolder(RING), id, 2.0, AttributeModifier.Operation.ADD_VALUE);
			//?} elif <1.20.4 {
			/*if (this != CROWN) { return; }
			ResourceLocation id = new ResourceLocation("mocap_accessories_test:crown");
			builder.addStackable(Attributes.MAX_HEALTH, id, 4.0, AttributeModifier.Operation.ADDITION);
			builder.addStackable(SlotAttribute.getSlotAttribute(RING), id, 2.0, AttributeModifier.Operation.ADDITION);
			*///?} elif =1.20.4 {
			/*Multimap<Attribute, AttributeModifier> map = HashMultimap.create();
			if (this != CROWN) { return map; }
			map.put(Attributes.MAX_HEALTH, new AttributeModifier(id, "test", 4.0, AttributeModifier.Operation.ADDITION));
			SlotAttribute.addSlotModifier(map, RING, id, 2.0, AttributeModifier.Operation.ADDITION);
			return map;
			*///?}
		}
	}

	/** Gold on the head, diamond on the back. */
	static class BlockRenderer implements AccessoryRenderer
	{
		//? if >=1.21.10 {
		@Override public <S extends LivingEntityRenderState> void render(AccessoryRenderState accessory, S state, EntityModel<S> model, PoseStack poses, SubmitNodeCollector buffers)
		//?} elif <1.21.3 {
		/*@Override public <M extends LivingEntity> void render(ItemStack stack, SlotReference slot, PoseStack poses, EntityModel<M> model, MultiBufferSource buffers,
				int light, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float headYaw, float headPitch)
		*///?} elif >=1.21.3 && <1.21.5 {
		/*@Override public <S extends LivingEntityRenderState> void render(ItemStack stack, SlotReference slot, PoseStack poses, EntityModel<S> model, S state,
				MultiBufferSource buffers, int light, float partialTicks)
		*///?} elif >=1.21.5 && <1.21.10 {
		/*@Override public <S extends LivingEntityRenderState> void render(ItemStack stack, SlotPath slot, PoseStack poses, EntityModel<S> model, S state,
				MultiBufferSource buffers, int light, float partialTicks)
		*///?}
		{
			//? if >=1.21.10 {
			if (!(state instanceof AvatarRenderState player)) { return; }
			ItemStack stack = accessory.getStateData(AccessoriesRenderStateKeys.ITEM_STACK);
			SlotPath slot = accessory.getStateData(AccessoriesRenderStateKeys.SLOT_PATH);
			//?} elif >=1.21.5 && <1.21.10 {
			/*if (!(state instanceof PlayerRenderState player)) { return; }
			*///?}
			boolean cosmetic = slot.slotName().equals(HEAD) && stack.getItem() == PACK;
			//? if >=1.21.10 {
			rendered.computeIfAbsent(player.id, (id) -> new TreeSet<>()).add(slot.slotName() + slot.index() + (cosmetic ? " cosmetic" : ""));
			draw(stack.getItem() == CROWN, poses, buffers, state.lightCoords);
			//?} elif <1.21.5 {
			/*rendered.computeIfAbsent(slot.entity().getId(), (id) -> new TreeSet<>()).add(slot.slotName() + slot.slot() + (cosmetic ? " cosmetic" : ""));
			draw(stack.getItem() == CROWN, poses, buffers, light);
			*///?} elif >=1.21.5 && <1.21.10 {
			/*rendered.computeIfAbsent(player.id, (id) -> new TreeSet<>()).add(slot.slotName() + slot.index() + (cosmetic ? " cosmetic" : ""));
			draw(stack.getItem() == CROWN, poses, buffers, light);
			*///?}
		}
	}

	//? if >=1.21.10 {
	static void draw(boolean crown, PoseStack poses, SubmitNodeCollector buffers, int light)
	//?} elif <1.21.10 {
	/*static void draw(boolean crown, PoseStack poses, MultiBufferSource buffers, int light)
	*///?}
	{
		poses.pushPose();
		poses.translate(0.0f, crown ? -0.75f : 0.3f, crown ? 0.0f : 0.35f);
		poses.mulPose(Axis.XP.rotationDegrees(180.0f));
		poses.scale(0.8f, 0.8f, 0.8f);
		//? if >=1.21.10 {
		ItemStackRenderState item = new ItemStackRenderState();
		Minecraft.getInstance().getItemModelResolver().updateForTopItem(item, new ItemStack(crown ? Items.GOLD_BLOCK : Items.DIAMOND_BLOCK), ItemDisplayContext.FIXED,
				Minecraft.getInstance().level, null, 0);
		item.submit(poses, buffers, light, OverlayTexture.NO_OVERLAY, 0);
		//?} elif <1.21.10 {
		/*Minecraft.getInstance().getItemRenderer().renderStatic(new ItemStack(crown ? Items.GOLD_BLOCK : Items.DIAMOND_BLOCK), ItemDisplayContext.FIXED,
				light, OverlayTexture.NO_OVERLAY, poses, buffers, Minecraft.getInstance().level, 0);
		*///?}
		poses.popPose();
	}
}
