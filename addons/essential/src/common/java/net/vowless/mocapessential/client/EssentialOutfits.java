package net.vowless.mocapessential.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import gg.essential.Essential;
import gg.essential.cosmetics.EquippedCosmetic;
import gg.essential.gui.elementa.state.v2.MutableState;
import gg.essential.gui.elementa.state.v2.StateKt;
import gg.essential.mixins.impl.client.entity.AbstractClientPlayerExt;
import gg.essential.mod.cosmetics.CosmeticSlot;
import gg.essential.mod.cosmetics.settings.CosmeticSetting;
import gg.essential.network.connectionmanager.cosmetics.CosmeticsData;
import gg.essential.network.cosmetics.Cosmetic;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.vowless.mocapessential.MocapEssential;
import net.vowless.mocapessential.network.OutfitPayload;
import org.jetbrains.annotations.Nullable;

import java.util.*;
//? if >=1.21.1 {
import java.util.function.Consumer;
//?} elif <1.21.1 {
/*import java.util.function.BooleanSupplier;
*///?}

/** Client side, only loaded with Essential. Sends what the player wears and puts recorded outfits on actors. */
public class EssentialOutfits
{
	//? if >=1.21.1 {
	private static Consumer<OutfitPayload> sender = (payload) -> {};
	//?} elif <1.21.1 {
	/*private static BooleanSupplier canSend = () -> false;
	*///?}
	private static @Nullable String lastSent = null;
	private static @Nullable String lastEmote = null;
	private static @Nullable Object lastEmoteModel = null;
	private static int restarts = 0;
	private static final Map<Player, Applied> applied = new WeakHashMap<>();

	//? if >=1.21.1 {
	public static void init(Consumer<OutfitPayload> payloadSender)
	//?} elif <1.21.1 {
	/*/^* @param canSendSupplier checks if the server knows the packet with the outfit ^/
	public static void init(BooleanSupplier canSendSupplier)
	*///?}
	{
		//? if >=1.21.1 {
		sender = payloadSender;
		//?} elif <1.21.1 {
		/*canSend = canSendSupplier;
		*///?}
	}

	public static void tick(Minecraft minecraft)
	{
		if (minecraft.player == null || minecraft.level == null)
		{
			lastSent = null;
			lastEmote = null;
			lastEmoteModel = null;
			return;
		}

		try
		{
			AbstractClientPlayerExt self = (AbstractClientPlayerExt)minecraft.player;
			Map<CosmeticSlot, EquippedCosmetic> worn = self.getCosmeticsSource().getUntracked();
			String outfit = encode(worn, countRestarts(self, worn.get(CosmeticSlot.EMOTE)));
			//? if >=1.21.1 {
			if (!outfit.equals(lastSent))
			//?} elif <1.21.1 {
			/*if (!outfit.equals(lastSent) && minecraft.getConnection() != null && canSend.getAsBoolean())
			*///?}
			{
				//? if >=1.21.1 {
				sender.accept(new OutfitPayload(outfit));
				//?} elif <1.21.1 {
				/*net.minecraft.network.FriendlyByteBuf buf = new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
				new OutfitPayload(outfit).write(buf);
				minecraft.getConnection().send(new net.minecraft.network.protocol.game.ServerboundCustomPayloadPacket(OutfitPayload.ID, buf));
				*///?}
				lastSent = outfit;
			}

			for (Map.Entry<UUID, String> entry : ActorOutfits.OUTFITS.entrySet())
			{
				Player actor = minecraft.level.getPlayerByUUID(entry.getKey());
				if (actor instanceof AbstractClientPlayerExt ext) { apply(actor, ext, entry.getValue()); }
			}
		}
		catch (Exception e) { MocapEssential.LOGGER.error("Failed to update Essential outfits", e); }
	}

	private static void apply(Player actor, AbstractClientPlayerExt ext, String outfit)
	{
		Applied previous = applied.get(actor);
		if (previous != null && previous.outfit.equals(outfit)) { return; }

		Map<CosmeticSlot, EquippedCosmetic> cosmetics = decode(outfit);
		if (cosmetics == null) { return; } // cosmetics aren't loaded yet, try again next tick

		MutableState<Map<CosmeticSlot, EquippedCosmetic>> state;
		if (previous != null)
		{
			state = previous.state;
			state.set(cosmetics);
		}
		else
		{
			// replaces the cosmetics that Essential would look up by the UUID of the actor, which is random
			state = StateKt.mutableStateOf(cosmetics);
			ext.setCosmeticsSource(state);
		}
		if (previous != null && restartsOf(outfit) > restartsOf(previous.outfit) && cosmetics.containsKey(CosmeticSlot.EMOTE))
		{
			ext.getWearablesManager().resetModel(CosmeticSlot.EMOTE); // what Essential does when the emote is started again
		}
		applied.put(actor, new Applied(outfit, state));
	}

	/** Essential plays an emote again by replacing its model, the outfit stays the same. */
	private static int countRestarts(AbstractClientPlayerExt player, @Nullable EquippedCosmetic emote)
	{
		String id = emote != null ? emote.getId() : null;
		Object model = emote != null ? player.getWearablesManager().getModels().get(emote.getCosmetic()) : null;
		if (id == null || !id.equals(lastEmote)) { restarts = 0; }
		else if (model != null && lastEmoteModel != null && model != lastEmoteModel) { restarts++; }
		if (model != null || id == null) { lastEmoteModel = model; } // between removing the old model and adding the new one there is none
		lastEmote = id;
		return restarts;
	}

	private static int restartsOf(String outfit)
	{
		if (outfit.isEmpty()) { return 0; }
		JsonObject json = new JsonParser().parse(outfit).getAsJsonObject();
		return json.has("_restarts") ? json.get("_restarts").getAsInt() : 0;
	}

	private static String encode(Map<CosmeticSlot, EquippedCosmetic> cosmetics, int emoteRestarts)
	{
		if (cosmetics.isEmpty()) { return ""; }
		JsonObject json = new JsonObject();
		for (Map.Entry<CosmeticSlot, EquippedCosmetic> entry : cosmetics.entrySet())
		{
			JsonObject cosmetic = new JsonObject();
			cosmetic.addProperty("id", entry.getValue().getId());
			cosmetic.addProperty("settings", CosmeticSetting.Companion.getJson().encodeToString(
					BuiltinSerializersKt.ListSerializer(CosmeticSetting.Companion.serializer()), entry.getValue().getSettings()));
			json.add(entry.getKey().getId(), cosmetic);
		}
		if (emoteRestarts > 0) { json.addProperty("_restarts", emoteRestarts); }
		return json.toString();
	}

	/** @return null if a cosmetic isn't known yet */
	private static @Nullable Map<CosmeticSlot, EquippedCosmetic> decode(String outfit)
	{
		if (outfit.isEmpty()) { return Map.of(); }
		CosmeticsData data = Essential.getInstance().getConnectionManager().getCosmeticsManager().getCosmeticsData();
		Map<CosmeticSlot, EquippedCosmetic> cosmetics = new HashMap<>();
		JsonObject json = new JsonParser().parse(outfit).getAsJsonObject(); // old methods: the jar of Essential has an old gson in it
		for (Map.Entry<String, com.google.gson.JsonElement> slotEntry : json.entrySet())
		{
			String slot = slotEntry.getKey();
			if (slot.startsWith("_")) { continue; } // not a cosmetic
			JsonObject entry = slotEntry.getValue().getAsJsonObject();
			Cosmetic cosmetic = data.getCosmetic(entry.get("id").getAsString());
			if (cosmetic == null) { return null; }
			List<CosmeticSetting> settings = CosmeticSetting.Companion.fromJsonArray(entry.get("settings").getAsString());
			cosmetics.put(CosmeticSlot.Companion.of(slot), new EquippedCosmetic(cosmetic, settings));
		}
		return cosmetics;
	}

	private record Applied(String outfit, MutableState<Map<CosmeticSlot, EquippedCosmetic>> state) {}
}
