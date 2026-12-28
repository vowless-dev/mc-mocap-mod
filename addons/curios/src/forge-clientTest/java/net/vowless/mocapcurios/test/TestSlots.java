package net.vowless.mocapcurios.test;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
//? if >=1.20.6 {
import net.minecraft.core.Holder;
//?}
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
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
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
//? if >=1.20.2 {
import net.minecraftforge.network.PacketDistributor;
//?}
import net.minecraftforge.registries.RegisterEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
//? if >=1.20.2 {
import top.theillusivec4.curios.common.network.NetworkHandler;
//?}
import top.theillusivec4.curios.common.network.client.CPacketToggleRender;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Items and slots of Curios for the test. */
@Mod.EventBusSubscriber(modid = "mocap_curios", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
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
		event.register(Registries.ITEM, new ResourceLocation("mocap_curios:crown"), () -> CROWN = new Trinket());
		event.register(Registries.ITEM, new ResourceLocation("mocap_curios:pack"), () -> PACK = new Trinket());
	}

	@SubscribeEvent public static void setup(FMLClientSetupEvent event)
	{
		CuriosRendererRegistry.register(CROWN, BlockRenderer::new);
		CuriosRendererRegistry.register(PACK, BlockRenderer::new);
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
		//? if <1.20.2 || >=1.20.4 {
		return CuriosApi.getPlayerSlots(player).containsKey(slot);
		//?} elif =1.20.2 {
		/*return CuriosApi.getPlayerSlots().containsKey(slot);
		*///?}
	}

	static void put(ServerPlayer player, String slot, int index, boolean cosmetic, ItemStack stack)
	{
		var handler = CuriosApi.getCuriosInventory(player).orElseThrow(RuntimeException::new).getStacksHandler(slot).orElseThrow();
		(cosmetic ? handler.getCosmeticStacks() : handler.getStacks()).setStackInSlot(index, stack);
	}

	/** Like clicking the button in the inventory. */
	static void toggleFromClient(String slot, int index)
	{
		//? if >=1.20.2 {
		NetworkHandler.INSTANCE.send(new CPacketToggleRender(slot, index), PacketDistributor.SERVER.noArg());
		//?} elif <1.20.2 {
		/*top.theillusivec4.curios.common.network.NetworkHandler.INSTANCE.sendToServer(new CPacketToggleRender(slot, index));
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
		Trinket() { super(new Item.Properties().stacksTo(1)); }

		@Override public void curioTick(SlotContext ctx, ItemStack stack)
		{
			if (ctx.entity().level().isClientSide()) { return; }
			if (ctx.entity().getClass() == ServerPlayer.class) { playerTicks++; }
			else { actorTicks++; }
		}

		//? if >=1.20.6 {
		@Override public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext ctx, UUID id, ItemStack stack)
		//?} elif <1.20.6 {
		/*@Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(SlotContext ctx, UUID id, ItemStack stack)
		*///?}
		{
			//? if >=1.20.6 {
			Multimap<Holder<Attribute>, AttributeModifier> map = HashMultimap.create();
			//?} elif <1.20.6 {
			/*Multimap<Attribute, AttributeModifier> map = HashMultimap.create();
			*///?}
			if (this != CROWN) { return map; }
			//? if >=1.20.6 {
			map.put(Attributes.MAX_HEALTH, new AttributeModifier(id, "test", 4.0, AttributeModifier.Operation.ADD_VALUE));
			CuriosApi.addSlotModifier(map, RING, id, 2.0, AttributeModifier.Operation.ADD_VALUE);
			//?} elif <1.20.6 {
			/*map.put(Attributes.MAX_HEALTH, new AttributeModifier(id, "test", 4.0, AttributeModifier.Operation.ADDITION));
			CuriosApi.addSlotModifier(map, RING, id, 2.0, AttributeModifier.Operation.ADDITION);
			*///?}
			return map;
		}
	}

	/** Gold on the head, diamond on the back. */
	static class BlockRenderer implements ICurioRenderer
	{
		@Override public <T extends LivingEntity, M extends EntityModel<T>> void render(ItemStack stack, SlotContext ctx, PoseStack poses,
				RenderLayerParent<T, M> parent, MultiBufferSource buffers, int light, float limbSwing, float limbSwingAmount, float partialTicks,
				float ageInTicks, float headYaw, float headPitch)
		{
			rendered.computeIfAbsent(ctx.entity().getId(), (id) -> new TreeSet<>()).add(ctx.identifier() + ctx.index() + (ctx.cosmetic() ? " cosmetic" : ""));
			draw(stack.getItem() == CROWN, poses, buffers, light);
		}
	}

	static void draw(boolean crown, PoseStack poses, MultiBufferSource buffers, int light)
	{
		poses.pushPose();
		poses.translate(0.0f, crown ? -0.75f : 0.3f, crown ? 0.0f : 0.35f);
		poses.mulPose(Axis.XP.rotationDegrees(180.0f));
		poses.scale(0.8f, 0.8f, 0.8f);
		Minecraft.getInstance().getItemRenderer().renderStatic(new ItemStack(crown ? Items.GOLD_BLOCK : Items.DIAMOND_BLOCK), ItemDisplayContext.FIXED,
				light, OverlayTexture.NO_OVERLAY, poses, buffers, Minecraft.getInstance().level, 0);
		poses.popPose();
	}
}
