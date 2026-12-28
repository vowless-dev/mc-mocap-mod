package net.vowless.mocapfigura;

import com.google.common.collect.Iterables;
import com.google.gson.JsonObject;
import com.mojang.authlib.properties.Property;
//? if >=1.20.2 {
import com.mojang.util.UndashedUuid;
//?} elif <1.20.2 {
/*import com.mojang.util.UUIDTypeAdapter;
*///?}
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.Entity;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import net.mt1006.mocap.api.v1.modifiers.MocapPlayerSkin;
import org.jetbrains.annotations.Nullable;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

/** The recorded player. Figura finds avatars by UUID, but a recording of mocap only has the name and the skin. */
public class AvatarOwner implements MocapStateAction
{
	private final UUID uuid;
	private final String name;

	private AvatarOwner(UUID uuid, String name)
	{
		this.uuid = uuid;
		this.name = name;
	}

	public AvatarOwner(Reader reader)
	{
		uuid = reader.readUUID();
		name = reader.readString();
	}

	public static @Nullable AvatarOwner fromEntity(Entity entity)
	{
		return entity instanceof ServerPlayer player ? new AvatarOwner(player.getUUID(), player.getGameProfile().getName()) : null;
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		return !uuid.equals(((AvatarOwner)previousAction).uuid);
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addUUID(uuid);
		writer.addString(name);
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (!(ctx.getEntity() instanceof ServerPlayer actor)) { return Result.IGNORED; }
		boolean show = MocapFigura.showAvatars == null || MocapFigura.showAvatars.get(ctx);
		MocapFigura.setAvatar(actor, show ? getPlayer(ctx, actor) : null);
		return Result.OK;
	}

	/** The avatar belongs to the same player as the skin. Skins from files and MineSkin don't belong to anyone. */
	private @Nullable UUID getPlayer(MocapActionContext ctx, ServerPlayer actor)
	{
		String newName = ctx.getModifiers().getPlayerName();
		UUID player = (newName != null && !newName.isBlank()) ? findPlayer(actor, newName) : uuid; // blank only hides it

		MocapPlayerSkin skin = ctx.getModifiers().getPlayerSkin();
		if (skin.getPath() == null) { return player; }
		return switch (skin.getSource())
		{
			case DEFAULT -> player;
			case FROM_PLAYER ->
			{
				UUID skinOwner = findPlayer(actor, skin.getPath());
				yield skinOwner != null ? skinOwner : player; // mocap also keeps the previous skin if there is no such player
			}
			case FROM_FILE, FROM_MINESKIN -> null;
		};
	}

	private @Nullable UUID findPlayer(ServerPlayer actor, String playerName)
	{
		if (playerName.equalsIgnoreCase(name)) { return uuid; }
		ServerPlayer onlinePlayer = actor.server.getPlayerList().getPlayerByName(playerName);
		if (onlinePlayer != null) { return onlinePlayer.getUUID(); }

		// mocap already downloaded the skin, and it contains the UUID of its owner
		Property textures = Iterables.getFirst(actor.getGameProfile().getProperties().get("textures"), null);
		if (textures == null) { return null; }
		try
		{
			//? if >=1.20.2 {
			JsonObject json = GsonHelper.parse(new String(Base64.getDecoder().decode(textures.value()), StandardCharsets.UTF_8));
			//?} elif <1.20.2 {
			/*JsonObject json = GsonHelper.parse(new String(Base64.getDecoder().decode(textures.getValue()), StandardCharsets.UTF_8));
			*///?}
			return playerName.equalsIgnoreCase(json.get("profileName").getAsString())
					//? if >=1.20.2 {
					? UndashedUuid.fromStringLenient(json.get("profileId").getAsString()) : null;
					//?} elif <1.20.2 {
/*					? UUIDTypeAdapter.fromString(json.get("profileId").getAsString()) : null;
					*///?}
		}
		catch (RuntimeException e)
		{
			MocapFigura.LOGGER.warn("Failed to read owner of the skin of {}: {}", playerName, e.toString());
			return null;
		}
	}
}
