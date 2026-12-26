package net.mt1006.mocap.utils;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.Agent;
import com.google.common.collect.Iterables;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.ProfileLookupCallback;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.properties.Property;
import com.mojang.util.UUIDTypeAdapter;
import net.minecraft.server.MinecraftServer;
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.api.v1.controller.config.MocapPlayerNameHandling;
import net.mt1006.mocap.mocap.settings.Settings;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Locale;
import java.util.UUID;

public class ProfileUtils
{
	private static final int TIMEOUT_MS = 5000;
	private static final ProfileDiskCache diskCache = new ProfileDiskCache();
	private static final Cache<String, Profile> cache = new Cache<>("profiles - case sensitive", 4096);
	private static final Cache<String, Profile> cacheInsensitive = new Cache<>("profiles - case insensitive", 4096);

	private static boolean isValidPlayerName(String name)
	{
		return name.length() <= 16 && name.chars().noneMatch((c) -> c <= 32 || c >= 127);
	}

	public static Profile getProfile(MinecraftServer server, MocapPlayerNameHandling mode, String name, boolean withSkin)
	{
		if (mode == MocapPlayerNameHandling.DISABLE_LOADING_PROFILES) { return Profile.withoutSkin(name); }

		Profile cachedProfile = getFromCache(mode, name, withSkin);
		if (cachedProfile != null) { return cachedProfile; }
		if (!isValidPlayerName(name)) { return cacheAndReturn(Profile.withoutSkin(name)); }

		ProfileDiskCache.Entry savedProfile = diskCache.get(name, false);
		if (savedProfile != null && (mode != MocapPlayerNameHandling.MATCH_EXACT_NAME || name.equals(savedProfile.name())))
		{
			Profile profile = cacheAndReturn(Profile.withSkin(savedProfile.name(), savedProfile.toProperty()));
			if (!withSkin) { profile = profile.withoutSkin(); }
			return mode == MocapPlayerNameHandling.IGNORE_CASING ? profile.withName(name) : profile;
		}

		NameAndIdResult nameAndId = fetchNameAndId(server.getProfileRepository(), name);
		if (nameAndId.val == null)
		{
			return nameAndId.rateLimited ? getOutdated(name) : cacheAndReturn(Profile.withoutSkin(name));
		}

		if (mode == MocapPlayerNameHandling.MATCH_EXACT_NAME && !name.equals(nameAndId.val.getName()))
		{
			cacheAndReturn(Profile.fromPartialFetch(nameAndId.val));

			Profile exactNameProfile = Profile.withoutSkin(name);
			cache.put(name, exactNameProfile); // we don't want to put it into cacheInsensitive (what cacheAndReturn does)
			return exactNameProfile;
		}

		Profile newProfile = cacheAndReturn(withSkin
				? fetchFullProfile(server.getSessionService(), nameAndId.val)
				: Profile.fromPartialFetch(nameAndId.val));
		if (newProfile.rateLimited) { newProfile = getOutdated(newProfile.name); }
		else if (newProfile.skin != null) { diskCache.put(newProfile.name, newProfile.skin); }
		return mode == MocapPlayerNameHandling.IGNORE_CASING ? newProfile.withName(name) : newProfile;
	}

	private static Profile getOutdated(String name)
	{
		ProfileDiskCache.Entry savedProfile = diskCache.get(name, true);
		return savedProfile != null ? Profile.withSkin(name, savedProfile.toProperty()) : Profile.rateLimited(name);
	}

	/** Returns true if getting this profile requires downloading it, which blocks the thread. */
	public static boolean requiresDownload(String name)
	{
		return isValidPlayerName(name) && getFromCache(MocapPlayerNameHandling.IGNORE_CASING, name, true) == null
				&& diskCache.get(name, false) == null;
	}

	/** Downloads profiles without blocking the server and then executes the task on the server thread. */
	public static void preload(MinecraftServer server, Collection<String> names, Runnable then)
	{
		Thread thread = new Thread(() ->
		{
			for (String name : names)
			{
				try { getProfile(server, MocapPlayerNameHandling.IGNORE_CASING, name, true); }
				catch (Exception e) { MocapMod.LOGGER.warn("Failed to load profile \"{}\": {}", name, e.toString()); }
			}
			server.execute(then);
		}, "Mocap profile loader");
		thread.setDaemon(true);
		thread.start();
	}

	public static GameProfile createGameProfile(String name, @Nullable Property skin, @Nullable Property customSkin)
	{
		GameProfile profile = new GameProfile(UUID.randomUUID(), name);
		if (skin != null) { profile.getProperties().put(skin.getName(), skin); }
		if (customSkin != null) { profile.getProperties().put(customSkin.getName(), customSkin); }
		return profile;
	}

	public static void clearCache()
	{
		cache.clear();
		cacheInsensitive.clear();
		diskCache.clear();
	}

	/** Authlib of this version can only send requests with an access token. Returns null if there is no such player. */
	private static @Nullable JsonObject download(String url) throws IOException, RateLimitedException
	{
		HttpURLConnection connection = (HttpURLConnection)URI.create(url).toURL().openConnection();
		connection.setConnectTimeout(TIMEOUT_MS);
		connection.setReadTimeout(TIMEOUT_MS);
		try
		{
			int status = connection.getResponseCode();
			if (status == 429) { throw new RateLimitedException(); }
			if (status != 200) { return null; }
			try (InputStreamReader reader = new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))
			{
				return new JsonParser().parse(reader).getAsJsonObject();
			}
		}
		finally { connection.disconnect(); }
	}

	private static NameAndIdResult fetchNameAndId(GameProfileRepository profileRepository, String playerName)
	{
		if (Settings.USE_AUTHLIB_SERVICES.val)
		{
			ProfileLookup profileLookup = new ProfileLookup();
			profileRepository.findProfilesByNames(new String[]{playerName}, Agent.MINECRAFT, profileLookup);
			return new NameAndIdResult(profileLookup.profile);
		}

		try
		{
			JsonObject json = download("https://api.mojang.com/users/profiles/minecraft/" + playerName.toLowerCase(Locale.ROOT));
			return new NameAndIdResult(json != null
					? new GameProfile(UUIDTypeAdapter.fromString(json.get("id").getAsString()), json.get("name").getAsString()) : null);
		}
		catch (RateLimitedException e) { return new NameAndIdResult(null, true); }
		catch (IOException | RuntimeException e) { return new NameAndIdResult(null); }
	}

	private static Profile fetchFullProfile(MinecraftSessionService sessionService, GameProfile nameAndId)
	{
		if (Settings.USE_AUTHLIB_SERVICES.val)
		{
			GameProfile profile = sessionService.fillProfileProperties(new GameProfile(nameAndId.getId(), nameAndId.getName()), true);
			return Profile.withSkin(nameAndId.getName(), Iterables.getFirst(profile.getProperties().get("textures"), null));
		}

		try
		{
			JsonObject json = download("https://sessionserver.mojang.com/session/minecraft/profile/"
					+ UUIDTypeAdapter.fromUUID(nameAndId.getId()) + "?unsigned=false");
			if (json != null)
			{
				for (JsonElement element : json.getAsJsonArray("properties"))
				{
					JsonObject property = element.getAsJsonObject();
					if (!property.get("name").getAsString().equals("textures")) { continue; }

					String signature = property.has("signature") ? property.get("signature").getAsString() : null;
					return Profile.withSkin(nameAndId.getName(), new Property("textures", property.get("value").getAsString(), signature));
				}
			}
		}
		catch (RateLimitedException e) { return Profile.rateLimited(nameAndId.getName()); }
		catch (IOException | RuntimeException ignored) {}
		return Profile.withoutSkin(nameAndId.getName());
	}

	public static @Nullable Profile getFromCache(MocapPlayerNameHandling mode, String name, boolean withSkin)
	{
		Profile profile = switch (mode)
		{
			case IGNORE_CASING, IGNORE_AND_REPLACE_CASING -> cacheInsensitive.get(name.toLowerCase(Locale.ROOT));
			case MATCH_EXACT_NAME -> cache.get(name);
			case DISABLE_LOADING_PROFILES -> throw new IllegalStateException("Unexpected value: " + mode);
		};

		if (profile == null || (profile.partialFetch && withSkin)) { return null; }
		if (profile.skin != null && !withSkin) { profile = profile.withoutSkin(); }

		return mode == MocapPlayerNameHandling.IGNORE_CASING ? profile.withName(name) : profile;
	}

	public static Profile cacheAndReturn(Profile profile)
	{
		if (!profile.rateLimited)
		{
			Profile prevVal = cache.get(profile.name);
			if (prevVal == null || prevVal.partialFetch) { cache.put(profile.name, profile); }

			String lowercaseName = profile.name.toLowerCase(Locale.ROOT);
			Profile prevInsensitiveVal = cacheInsensitive.get(lowercaseName);
			if (prevInsensitiveVal == null || prevInsensitiveVal.partialFetch) { cacheInsensitive.put(lowercaseName, profile); }
		}
		return profile;
	}

	private static class RateLimitedException extends Exception {}

	private record NameAndIdResult(@Nullable GameProfile val, boolean rateLimited)
	{
		public NameAndIdResult(@Nullable GameProfile val)
		{
			this(val, false);
		}
	}

	public static class Profile
	{
		public final String name;
		public final @Nullable Property skin;
		public final boolean rateLimited;
		public final boolean partialFetch;

		public static Profile withoutSkin(String name)
		{
			return new Profile(name, null, false, false);
		}

		public static Profile withSkin(String name, @Nullable Property skin)
		{
			return new Profile(name, skin, false, false);
		}

		private static Profile rateLimited(String name)
		{
			return new Profile(name, null, true, false);
		}

		private static Profile fromPartialFetch(GameProfile nameAndId)
		{
			return new Profile(nameAndId.getName(), null, false, true);
		}

		private Profile(String name, @Nullable Property skin, boolean rateLimited, boolean partialFetch)
		{
			this.name = name;
			this.skin = skin;
			this.rateLimited = rateLimited;
			this.partialFetch = partialFetch;
		}

		public Profile withName(String newName)
		{
			return new Profile(newName, skin, rateLimited, partialFetch);
		}

		public Profile withoutSkin()
		{
			return new Profile(name, null, rateLimited, partialFetch);
		}
	}

	private static class ProfileLookup implements ProfileLookupCallback
	{
		public @Nullable GameProfile profile = null;

		@Override public void onProfileLookupSucceeded(GameProfile profile)
		{
			this.profile = profile;
		}

		@Override public void onProfileLookupFailed(GameProfile profile, Exception exception) {}
	}
}
