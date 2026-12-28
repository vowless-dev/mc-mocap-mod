package net.vowless.mocapcurios.test;

//? if <1.21.4 {
/*import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
*///?}
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
//? if >=1.21.10 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
//?} elif <1.21.4 {
/*import net.minecraft.client.renderer.MultiBufferSource;
*///?} elif >=1.21.4 && <1.21.10 {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
*///?}
import net.minecraft.client.renderer.entity.RenderLayerParent;
//? if >=1.21.10 {
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
//?} elif >=1.21.4 && <1.21.10 {
/*import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
*///?}
import net.minecraft.client.renderer.texture.OverlayTexture;
//? if >=1.20.6 && <1.21.4 {
/*import net.minecraft.core.Holder;
*///?}
import net.minecraft.core.registries.Registries;
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
//?} elif <1.21.4 {
/*import net.minecraft.resources.ResourceLocation;
*///?} elif >=1.21.4 && <1.21.11 {
/*import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.server.level.ServerPlayer;
//? if <1.21.4 {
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
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
//? if >=1.20.6 {
import net.neoforged.fml.common.EventBusSubscriber;
//?} elif <1.20.6 {
/*import net.neoforged.fml.common.Mod;
*///?}
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
//? if >=1.21.8 {
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
//?} elif >=1.20.4 && <1.21.8 {
/*import net.neoforged.neoforge.network.PacketDistributor;
*///?}
import net.neoforged.neoforge.registries.RegisterEvent;
//? if >=1.21.4 {
import top.theillusivec4.curios.api.CurioAttributeModifiers;
//?}
import top.theillusivec4.curios.api.CuriosApi;
//? if >=1.21.4 {
import top.theillusivec4.curios.api.CuriosSlotTypes;
//?}
import top.theillusivec4.curios.api.SlotContext;
//? if <1.21.4 {
/*import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
*///?}
import top.theillusivec4.curios.api.client.ICurioRenderer;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import top.theillusivec4.curios.common.network.client.CPacketToggleRender;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
//? if <1.21.1 {
/*import java.util.UUID;
*///?}
import java.util.concurrent.ConcurrentHashMap;

/** Items and slots of Curios for the test. */
//? if >=1.21.8 {
@EventBusSubscriber(modid = "mocap_curios", value = Dist.CLIENT)
//?} elif <1.20.6 {
/*@Mod.EventBusSubscriber(modid = "mocap_curios", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
*///?} elif >=1.20.6 && <1.21.8 {
/*@EventBusSubscriber(modid = "mocap_curios", bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
*///?}
public class TestSlots
{
	static final String HEAD = "head", BACK = "back", RING = "ring", SPECIAL = "special";
	static final boolean COSMETICS = true;
	static final List<String> DRAWN = List.of("[head0]", "[back0, head0]", "[head0]", "[back0, head0]", "[back0, head0 cosmetic]");
	static Item CROWN, PACK;
	static final Map<Integer, TreeSet<String>> rendered = new ConcurrentHashMap<>();
	static volatile int actorTicks = 0, playerTicks = 0;

	@SubscribeEvent public static void register(RegisterEvent event)
	{
		//? if >=1.21.11 {
		event.register(Registries.ITEM, Identifier.parse("mocap_curios:crown"), () -> CROWN = new Trinket("crown"));
		event.register(Registries.ITEM, Identifier.parse("mocap_curios:pack"), () -> PACK = new Trinket("pack"));
		//?} elif <1.21.1 {
		/*event.register(Registries.ITEM, new ResourceLocation("mocap_curios:crown"), () -> CROWN = new Trinket());
		event.register(Registries.ITEM, new ResourceLocation("mocap_curios:pack"), () -> PACK = new Trinket());
		*///?} elif =1.21.1 {
		/*event.register(Registries.ITEM, ResourceLocation.parse("mocap_curios:crown"), () -> CROWN = new Trinket());
		event.register(Registries.ITEM, ResourceLocation.parse("mocap_curios:pack"), () -> PACK = new Trinket());
		*///?} elif >=1.21.4 && <1.21.11 {
		/*event.register(Registries.ITEM, ResourceLocation.parse("mocap_curios:crown"), () -> CROWN = new Trinket("crown"));
		event.register(Registries.ITEM, ResourceLocation.parse("mocap_curios:pack"), () -> PACK = new Trinket("pack"));
		*///?}
	}

	@SubscribeEvent public static void setup(FMLClientSetupEvent event)
	{
		//? if >=1.21.4 {
		ICurioRenderer.register(CROWN, BlockRenderer::new);
		ICurioRenderer.register(PACK, BlockRenderer::new);
		//?} elif <1.21.4 {
		/*CuriosRendererRegistry.register(CROWN, BlockRenderer::new);
		CuriosRendererRegistry.register(PACK, BlockRenderer::new);
		*///?}
	}

	static Map<String, ItemStack> worn(Player player)
	{
		Map<String, ItemStack> map = new TreeMap<>();
		CuriosApi.getCuriosInventory(player).ifPresent((inventory) -> inventory.getCurios().forEach((slot, handler) ->
		{
			for (int i = 0; i < handler.getSlots(); i++)
			{
				String hidden = handler.getRenders().get(i) ? "" : " hidden";
				ItemStack stack = handler.getStacks().getStackInSlot(i), cosmetic = handler.getCosmeticStacks().getStackInSlot(i);
				if (!stack.isEmpty()) { map.put(slot + i + hidden, stack); }
				if (!cosmetic.isEmpty()) { map.put(slot + i + " cosmetic" + hidden, cosmetic); }
			}
		}));
		return map;
	}

	static boolean hasSlot(Player player, String slot)
	{
		//? if >=1.21.4 {
		return CuriosSlotTypes.getDefaultPlayerSlotTypes(player.level().isClientSide()).containsKey(slot);
		//?} elif <1.20.4 {
		/*return CuriosApi.getPlayerSlots().containsKey(slot);
		*///?} elif >=1.20.4 && <1.21.4 {
		/*return CuriosApi.getPlayerSlots(player).containsKey(slot);
		*///?}
	}

	static void put(ServerPlayer player, String slot, int index, boolean cosmetic, ItemStack stack)
	{
		//? if >=1.20.6 {
		var handler = CuriosApi.getCuriosInventory(player).orElseThrow().getStacksHandler(slot).orElseThrow();
		//?} elif <1.20.6 {
		/*var handler = CuriosApi.getCuriosInventory(player).orElseThrow(RuntimeException::new).getStacksHandler(slot).orElseThrow();
		*///?}
		(cosmetic ? handler.getCosmeticStacks() : handler.getStacks()).setStackInSlot(index, stack);
	}

	/** Like clicking the button in the inventory. */
	static void toggleFromClient(String slot, int index)
	{
		//? if >=1.21.8 {
		ClientPacketDistributor.sendToServer(new CPacketToggleRender(slot, index));
		//?} elif <1.20.4 {
		/*top.theillusivec4.curios.common.network.NetworkHandler.INSTANCE.sendToServer(new CPacketToggleRender(slot, index));
		*///?} elif =1.20.4 {
		/*PacketDistributor.SERVER.noArg().send(new CPacketToggleRender(slot, index));
		*///?} elif >=1.20.6 && <1.21.8 {
		/*PacketDistributor.sendToServer(new CPacketToggleRender(slot, index));
		*///?}
	}

	static Map<String, String> dataPack()
	{
		return Map.of("data/testpack/curios/slots/special.json", "{ \"size\": 1 }",
				"data/testpack/curios/entities/special.json", "{ \"entities\": [\"player\"], \"slots\": [\"special\"] }");
	}

	/** Gives health and two more rings. */
	static class Trinket extends Item implements ICurioItem
	{
		//? if >=1.21.11 {
		Trinket(String name) { super(new Item.Properties().stacksTo(1).setId(ResourceKey.create(Registries.ITEM, Identifier.parse("mocap_curios:" + name)))); }
		//?} elif <1.21.4 {
		/*Trinket() { super(new Item.Properties().stacksTo(1)); }
		*///?} elif >=1.21.4 && <1.21.11 {
		/*Trinket(String name) { super(new Item.Properties().stacksTo(1).setId(ResourceKey.create(Registries.ITEM, ResourceLocation.parse("mocap_curios:" + name)))); }
		*///?}

		@Override public void curioTick(SlotContext ctx, ItemStack stack)
		{
			if (ctx.entity().level().isClientSide()) { return; }
			if (ctx.entity().getClass() == ServerPlayer.class) { playerTicks++; }
			else { actorTicks++; }
		}

		//? if >=1.21.4 {
		@Override public CurioAttributeModifiers getDefaultCurioAttributeModifiers(ItemStack stack)
		//?} elif <1.20.6 {
		/*@Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(SlotContext ctx, UUID id, ItemStack stack)
		*///?} elif =1.20.6 {
		/*@Override public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext ctx, UUID id, ItemStack stack)
		*///?} elif =1.21.1 {
		/*@Override public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext ctx, ResourceLocation id, ItemStack stack)
		*///?}
		{
			//? if >=1.21.11 {
			if (this != CROWN) { return CurioAttributeModifiers.EMPTY; }
			Identifier id = Identifier.parse("mocap_curios:crown");
			return CurioAttributeModifiers.builder()
					.addModifier(Attributes.MAX_HEALTH, new AttributeModifier(id, 4.0, AttributeModifier.Operation.ADD_VALUE))
					.addSlotModifier(RING, new AttributeModifier(id, 2.0, AttributeModifier.Operation.ADD_VALUE)).build();
			//?} elif <1.20.6 {
			/*Multimap<Attribute, AttributeModifier> map = HashMultimap.create();
			if (this != CROWN) { return map; }
			map.put(Attributes.MAX_HEALTH, new AttributeModifier(id, "test", 4.0, AttributeModifier.Operation.ADDITION));
			CuriosApi.addSlotModifier(map, RING, id, 2.0, AttributeModifier.Operation.ADDITION);
			return map;
			*///?} elif =1.20.6 {
			/*Multimap<Holder<Attribute>, AttributeModifier> map = HashMultimap.create();
			if (this != CROWN) { return map; }
			map.put(Attributes.MAX_HEALTH, new AttributeModifier(id, "test", 4.0, AttributeModifier.Operation.ADD_VALUE));
			CuriosApi.addSlotModifier(map, RING, id, 2.0, AttributeModifier.Operation.ADD_VALUE);
			return map;
			*///?} elif =1.21.1 {
			/*Multimap<Holder<Attribute>, AttributeModifier> map = HashMultimap.create();
			if (this != CROWN) { return map; }
			map.put(Attributes.MAX_HEALTH, new AttributeModifier(id, 4.0, AttributeModifier.Operation.ADD_VALUE));
			CuriosApi.addSlotModifier(map, RING, id, 2.0, AttributeModifier.Operation.ADD_VALUE);
			return map;
			*///?} elif >=1.21.4 && <1.21.11 {
			/*if (this != CROWN) { return CurioAttributeModifiers.EMPTY; }
			ResourceLocation id = ResourceLocation.parse("mocap_curios:crown");
			return CurioAttributeModifiers.builder()
					.addModifier(Attributes.MAX_HEALTH, new AttributeModifier(id, 4.0, AttributeModifier.Operation.ADD_VALUE))
					.addSlotModifier(RING, new AttributeModifier(id, 2.0, AttributeModifier.Operation.ADD_VALUE)).build();
			*///?}
		}
	}

	/** Gold on the head, diamond on the back. */
	static class BlockRenderer implements ICurioRenderer
	{
		//? if >=1.21.10 {
		@Override public <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(ItemStack stack, SlotContext ctx, PoseStack poses,
				SubmitNodeCollector buffers, int light, S state, RenderLayerParent<S, M> parent, EntityRendererProvider.Context context, float headYaw, float headPitch)
		//?} elif <1.21.4 {
		/*@Override public <T extends LivingEntity, M extends EntityModel<T>> void render(ItemStack stack, SlotContext ctx, PoseStack poses,
				RenderLayerParent<T, M> parent, MultiBufferSource buffers, int light, float limbSwing, float limbSwingAmount, float partialTicks,
				float ageInTicks, float headYaw, float headPitch)
		*///?} elif >=1.21.4 && <1.21.10 {
		/*@Override public <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(ItemStack stack, SlotContext ctx, PoseStack poses,
				MultiBufferSource buffers, int light, S state, RenderLayerParent<S, M> parent, EntityRendererProvider.Context context, float headYaw, float headPitch)
		*///?}
		{
			rendered.computeIfAbsent(ctx.entity().getId(), (id) -> new TreeSet<>()).add(ctx.identifier() + ctx.index() + (ctx.cosmetic() ? " cosmetic" : ""));
			draw(stack.getItem() == CROWN, poses, buffers, light);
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
		//? if >=26.3 {
		poses.rotateDegrees(Axis.XP, 180.0f);
		//?} elif <26.3 {
		/*poses.mulPose(Axis.XP.rotationDegrees(180.0f));
		*///?}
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
