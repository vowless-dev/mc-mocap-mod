//? if <26.1 {
/*package net.vowless.mocaptrinkets.test;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.emi.trinkets.api.SlotAttributes;
import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.Trinket;
import dev.emi.trinkets.api.TrinketItem;
import dev.emi.trinkets.api.TrinketsApi;
import dev.emi.trinkets.api.client.TrinketRendererRegistry;
import net.minecraft.client.Minecraft;
//? if >=1.21.10 && <26.1 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
//?} elif <1.21.4 {
/^import net.minecraft.client.renderer.MultiBufferSource;
^///?} elif >=1.21.4 && <1.21.10 {
/^import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
^///?}
import net.minecraft.client.renderer.texture.OverlayTexture;
//? if >=1.20.6 && <26.1 {
import net.minecraft.core.Holder;
//?}
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
//? if =1.21.11 {
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
//?} elif <1.21.4 {
/^import net.minecraft.resources.ResourceLocation;
^///?} elif >=1.21.4 && <1.21.11 {
/^import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
^///?}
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
//? if <1.21.1 {
/^import java.util.UUID;
^///?}
import java.util.concurrent.ConcurrentHashMap;

/^* Items and slots of Trinkets for the test. ^/
public class TestSlots
{
	static final String HEAD = "head/hat", BACK = "chest/back", RING = "hand/ring", SPECIAL = "chest/special";
	static final boolean COSMETICS = false; // Trinkets has no cosmetic slots and can't hide them
	static final List<String> DRAWN = List.of("[head/hat0]", "[chest/back0, head/hat0]", "[chest/back0]");
	static Item CROWN, PACK;
	static final Map<Integer, TreeSet<String>> rendered = new ConcurrentHashMap<>();
	static volatile int actorTicks = 0, playerTicks = 0;

	static void register()
	{
		//? if =1.21.11 {
		CROWN = register(Identifier.parse("mocap_trinkets_test:crown"));
		PACK = register(Identifier.parse("mocap_trinkets_test:pack"));
		//?} elif <1.21.1 {
		/^CROWN = Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("mocap_trinkets_test:crown"), new TestTrinket());
		PACK = Registry.register(BuiltInRegistries.ITEM, new ResourceLocation("mocap_trinkets_test:pack"), new TestTrinket());
		^///?} elif =1.21.1 {
		/^CROWN = Registry.register(BuiltInRegistries.ITEM, ResourceLocation.parse("mocap_trinkets_test:crown"), new TestTrinket());
		PACK = Registry.register(BuiltInRegistries.ITEM, ResourceLocation.parse("mocap_trinkets_test:pack"), new TestTrinket());
		^///?} elif >=1.21.4 && <1.21.11 {
		/^CROWN = register(ResourceLocation.parse("mocap_trinkets_test:crown"));
		PACK = register(ResourceLocation.parse("mocap_trinkets_test:pack"));
		^///?}
		for (Item item : new Item[] {CROWN, PACK})
		{
			//? if >=1.21.4 && <26.1 {
			TrinketRendererRegistry.registerRenderer(item, (stack, slot, model, poses, buffers, light, state, limbAngle, limbDistance) ->
			//?} elif <1.21.4 {
			/^TrinketRendererRegistry.registerRenderer(item, (stack, slot, model, poses, buffers, light, entity, limbAngle, limbDistance, tickDelta, animation, headYaw, headPitch) ->
			^///?}
			{
				//? if >=1.21.10 && <26.1 {
				if (!(state instanceof AvatarRenderState player)) { return; }
				rendered.computeIfAbsent(player.id, (id) -> new TreeSet<>()).add(slot.inventory().getSlotType().getId() + slot.index());
				//?} elif <1.21.1 {
				/^rendered.computeIfAbsent(entity.getId(), (id) -> new TreeSet<>()).add(slot.inventory().getSlotType().getGroup() + "/" + slot.inventory().getSlotType().getName() + slot.index());
				^///?} elif =1.21.1 {
				/^rendered.computeIfAbsent(entity.getId(), (id) -> new TreeSet<>()).add(slot.inventory().getSlotType().getId() + slot.index());
				^///?} elif >=1.21.4 && <1.21.10 {
				/^if (!(state instanceof PlayerRenderState player)) { return; }
				rendered.computeIfAbsent(player.id, (id) -> new TreeSet<>()).add(slot.inventory().getSlotType().getId() + slot.index());
				^///?}
				draw(stack.getItem() == CROWN, poses, buffers, light);
			});
		}
	//? if =1.21.11 {
	}

	private static Item register(Identifier id)
	{
		return Registry.register(BuiltInRegistries.ITEM, id, new TestTrinket(ResourceKey.create(Registries.ITEM, id)));
	//?} elif >=1.21.4 && <1.21.11 {
	/^}

	private static Item register(ResourceLocation id)
	{
		return Registry.register(BuiltInRegistries.ITEM, id, new TestTrinket(ResourceKey.create(Registries.ITEM, id)));
	^///?}
	}

	static Map<String, ItemStack> worn(Player player)
	{
		Map<String, ItemStack> map = new TreeMap<>();
		TrinketsApi.getTrinketComponent(player).ifPresent((component) -> component.getInventory().forEach((group, slots) -> slots.forEach((slot, inventory) ->
		{
			for (int i = 0; i < inventory.getContainerSize(); i++)
			{
				if (!inventory.getItem(i).isEmpty()) { map.put(group + "/" + slot + i, inventory.getItem(i)); }
			}
		})));
		return map;
	}

	static boolean hasSlot(Player player, String slot)
	{
		String[] names = slot.split("/");
		return TrinketsApi.getTrinketComponent(player).orElseThrow().getInventory().getOrDefault(names[0], Map.of()).containsKey(names[1]);
	}

	static void put(ServerPlayer player, String slot, int index, boolean cosmetic, ItemStack stack)
	{
		String[] names = slot.split("/");
		TrinketsApi.getTrinketComponent(player).orElseThrow().getInventory().get(names[0]).get(names[1]).setItem(index, stack);
	}

	static void toggleFromClient(String slot, int index) {}

	static Map<String, String> dataPack()
	{
		return Map.of("data/trinkets/slots/chest/special.json", "{ \"icon\": \"trinkets:gui/slots/ring\" }",
				"data/trinkets/entities/special.json", "{ \"entities\": [\"player\"], \"slots\": [\"chest/special\"] }");
	}

	/^* Gives health and two more rings. ^/
	static class TestTrinket extends TrinketItem implements Trinket
	{
		//? if >=1.21.4 && <26.1 {
		TestTrinket(ResourceKey<Item> key) { super(new Item.Properties().stacksTo(1).setId(key)); }
		//?} elif <1.21.4 {
		/^TestTrinket() { super(new Item.Properties().stacksTo(1)); }
		^///?}

		@Override public void tick(ItemStack stack, SlotReference slot, LivingEntity entity)
		{
			if (entity.level().isClientSide()) { return; }
			if (entity.getClass() == ServerPlayer.class) { playerTicks++; }
			else { actorTicks++; }
		}

		//? if =1.21.11 {
		@Override public Multimap<Holder<Attribute>, AttributeModifier> getModifiers(ItemStack stack, SlotReference slot, LivingEntity entity, Identifier id)
		//?} elif <1.20.6 {
		/^@Override public Multimap<Attribute, AttributeModifier> getModifiers(ItemStack stack, SlotReference slot, LivingEntity entity, UUID id)
		^///?} elif =1.20.6 {
		/^@Override public Multimap<Holder<Attribute>, AttributeModifier> getModifiers(ItemStack stack, SlotReference slot, LivingEntity entity, UUID id)
		^///?} elif >=1.21.1 && <1.21.11 {
		/^@Override public Multimap<Holder<Attribute>, AttributeModifier> getModifiers(ItemStack stack, SlotReference slot, LivingEntity entity, ResourceLocation id)
		^///?}
		{
			//? if >=1.20.6 && <26.1 {
			Multimap<Holder<Attribute>, AttributeModifier> map = HashMultimap.create();
			//?} elif <1.20.6 {
			/^Multimap<Attribute, AttributeModifier> map = HashMultimap.create();
			^///?}
			if (this != CROWN) { return map; }
			//? if >=1.21.1 && <26.1 {
			map.put(Attributes.MAX_HEALTH, new AttributeModifier(id, 4.0, AttributeModifier.Operation.ADD_VALUE));
			SlotAttributes.addSlotModifier(map, RING, id, 2.0, AttributeModifier.Operation.ADD_VALUE);
			//?} elif <1.20.6 {
			/^map.put(Attributes.MAX_HEALTH, new AttributeModifier(id, "test", 4.0, AttributeModifier.Operation.ADDITION));
			SlotAttributes.addSlotModifier(map, RING, id, 2.0, AttributeModifier.Operation.ADDITION);
			^///?} elif =1.20.6 {
			/^map.put(Attributes.MAX_HEALTH, new AttributeModifier(id, "test", 4.0, AttributeModifier.Operation.ADD_VALUE));
			SlotAttributes.addSlotModifier(map, RING, id, 2.0, AttributeModifier.Operation.ADD_VALUE);
			^///?}
			return map;
		}
	}

	/^* Gold on the head, diamond on the back. ^/
	//? if >=1.21.10 && <26.1 {
	static void draw(boolean crown, PoseStack poses, SubmitNodeCollector buffers, int light)
	//?} elif <1.21.10 {
	/^static void draw(boolean crown, PoseStack poses, MultiBufferSource buffers, int light)
	^///?}
	{
		poses.pushPose();
		poses.translate(0.0f, crown ? -0.75f : 0.3f, crown ? 0.0f : 0.35f);
		poses.mulPose(Axis.XP.rotationDegrees(180.0f));
		poses.scale(0.8f, 0.8f, 0.8f);
		//? if >=1.21.10 && <26.1 {
		ItemStackRenderState item = new ItemStackRenderState();
		Minecraft.getInstance().getItemModelResolver().updateForTopItem(item, new ItemStack(crown ? Items.GOLD_BLOCK : Items.DIAMOND_BLOCK), ItemDisplayContext.FIXED,
				Minecraft.getInstance().level, null, 0);
		item.submit(poses, buffers, light, OverlayTexture.NO_OVERLAY, 0);
		//?} elif <1.21.10 {
		/^Minecraft.getInstance().getItemRenderer().renderStatic(new ItemStack(crown ? Items.GOLD_BLOCK : Items.DIAMOND_BLOCK), ItemDisplayContext.FIXED,
				light, OverlayTexture.NO_OVERLAY, poses, buffers, Minecraft.getInstance().level, 0);
		^///?}
		poses.popPose();
	}
}

*///?}