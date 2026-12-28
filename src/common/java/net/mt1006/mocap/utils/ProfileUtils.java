package net.mt1006.mocap.utils;

//? if >=1.21.10 {
import com.google.common.collect.HashMultimap;
//?} elif <1.20.2 {
/*import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.Agent;
*///?}
import com.google.common.collect.Iterables;
//? if >=1.21.10 {
import com.google.common.collect.Multimap;
//?}
import com.mojang.authlib.GameProfile;
//? if >=1.21.10 {
import com.mojang.authlib.exceptions.MinecraftClientException;
import com.mojang.authlib.exceptions.MinecraftClientHttpException;
import com.mojang.authlib.minecraft.client.MinecraftClient;
//?} elif <1.20.2 {
/*import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.ProfileLookupCallback;
import com.mojang.authlib.minecraft.MinecraftSessionService;
*///?} elif >=1.20.2 && <1.21.5 {
/*import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.ProfileLookupCallback;
import com.mojang.authlib.exceptions.MinecraftClientException;
import com.mojang.authlib.exceptions.MinecraftClientHttpException;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.minecraft.client.MinecraftClient;
*///?} elif >=1.21.5 && <1.21.10 {
/*import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.exceptions.MinecraftClientException;
import com.mojang.authlib.exceptions.MinecraftClientHttpException;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.minecraft.client.MinecraftClient;
*///?}
import com.mojang.authlib.properties.Property;
//? if >=26.4 {
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.authlib.services.ProfileResult;
import com.mojang.authlib.services.response.MinecraftProfilePropertiesResponse;
import com.mojang.authlib.services.response.NameAndId;
import com.mojang.util.UndashedUuid;
import net.minecraft.SharedConstants;
//?} elif <1.20.2 {
/*import com.mojang.util.UUIDTypeAdapter;
*///?} elif >=1.20.2 && <1.21.10 {
/*import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.authlib.yggdrasil.response.MinecraftProfilePropertiesResponse;
import com.mojang.util.UndashedUuid;
*///?} elif >=1.21.10 && <26.3 {
/*import com.mojang.authlib.properties.PropertyMap;
import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.authlib.yggdrasil.response.MinecraftProfilePropertiesResponse;
import com.mojang.authlib.yggdrasil.response.NameAndId;
import com.mojang.util.UndashedUuid;
*///?} elif =26.3 {
/*import com.mojang.authlib.properties.PropertyMap;
import com.mojang.authlib.services.ProfileResult;
import com.mojang.authlib.services.response.MinecraftProfilePropertiesResponse;
import com.mojang.authlib.services.response.NameAndId;
import com.mojang.util.UndashedUuid;
*///?}
import net.minecraft.server.MinecraftServer;
//? if >=1.21.10 {
import net.minecraft.server.Services;
import net.minecraft.util.StringUtil;
//?} elif >=1.20.6 && <1.21.10 {
/*import net.minecraft.util.StringUtil;
*///?}
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.api.v1.controller.config.MocapPlayerNameHandling;
import net.mt1006.mocap.mocap.settings.Settings;
import org.jetbrains.annotations.Nullable;

//? if >=1.20.2 {
import java.net.MalformedURLException;
import java.net.Proxy;
//?} elif <1.20.2 {
/*import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
*///?}
import java.net.URI;
//? if >=1.20.2 {
import java.net.URL;
//?} elif <1.20.2 {
/*import java.nio.charset.StandardCharsets;
*///?}
import java.util.Collection;
import java.util.Locale;
import java.util.UUID;

public class ProfileUtils
{
	//? if >=26.4 {
	private static final MinecraftClient client = MinecraftClient.unauthenticated(Proxy.NO_PROXY, SharedConstants.getCurrentVersion().name());
	//?} elif <1.20.2 {
	/*private static final int TIMEOUT_MS = 5000;
	*///?} elif >=1.20.2 && <26.4 {
	/*private static final MinecraftClient client = MinecraftClient.unauthenticated(Proxy.NO_PROXY);
	*///?}
	private static final ProfileDiskCache diskCache = new ProfileDiskCache();
	private static final Cache<String, Profile> cache = new Cache<>("profiles - case sensitive", 4096);
	private static final Cache<String, Profile> cacheInsensitive = new Cache<>("profiles - case insensitive", 4096);
//? if <1.20.6 {
/*
	private static boolean isValidPlayerName(String name)
	{
		return name.length() <= 16 && name.chars().noneMatch((c) -> c <= 32 || c >= 127);
	}
*///?}

	public static Profile getProfile(MinecraftServer server, MocapPlayerNameHandling mode, String name, boolean withSkin)
	{
		if (mode == MocapPlayerNameHandling.DISABLE_LOADING_PROFILES) { return Profile.withoutSkin(name); }

		Profile cachedProfile = getFromCache(mode, name, withSkin);
		if (cachedProfile != null) { return cachedProfile; }
		//? if >=1.20.6 {
		if (!StringUtil.isValidPlayerName(name)) { return cacheAndReturn(Profile.withoutSkin(name)); }
		//?} elif <1.20.6 {
		/*if (!isValidPlayerName(name)) { return cacheAndReturn(Profile.withoutSkin(name)); }
		*///?}

		ProfileDiskCache.Entry savedProfile = diskCache.get(name, false);
		if (savedProfile != null && (mode != MocapPlayerNameHandling.MATCH_EXACT_NAME || name.equals(savedProfile.name())))
		{
			Profile profile = cacheAndReturn(Profile.withSkin(savedProfile.name(), savedProfile.toProperty()));
			if (!withSkin) { profile = profile.withoutSkin(); }
			return mode == MocapPlayerNameHandling.IGNORE_CASING ? profile.withName(name) : profile;
		}

		//? if >=1.21.10 {
		Services services = server.services();
		NameAndIdResult nameAndId = fetchNameAndId(services, name);
		//?} elif <1.21.10 {
		/*NameAndIdResult nameAndId = fetchNameAndId(server.getProfileRepository(), name);
		*///?}
		if (nameAndId.val == null)
		{
			return nameAndId.rateLimited ? getOutdated(name) : cacheAndReturn(Profile.withoutSkin(name));
		}

		//? if >=1.21.10 {
		if (mode == MocapPlayerNameHandling.MATCH_EXACT_NAME && !name.equals(nameAndId.val.name()))
		//?} elif <1.21.10 {
		/*if (mode == MocapPlayerNameHandling.MATCH_EXACT_NAME && !name.equals(nameAndId.val.getName()))
		*///?}
		{
			cacheAndReturn(Profile.fromPartialFetch(nameAndId.val));

			Profile exactNameProfile = Profile.withoutSkin(name);
			cache.put(name, exactNameProfile); // we don't want to put it into cacheInsensitive (what cacheAndReturn does)
			return exactNameProfile;
		}

		Profile newProfile = cacheAndReturn(withSkin
				//? if >=1.21.10 {
				? fetchFullProfile(services, nameAndId.val)
				//?} elif <1.21.10 {
/*				? fetchFullProfile(server.getSessionService(), nameAndId.val)
				*///?}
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
		//? if >=1.20.6 {
		return StringUtil.isValidPlayerName(name) && getFromCache(MocapPlayerNameHandling.IGNORE_CASING, name, true) == null
		//?} elif <1.20.6 {
		/*return isValidPlayerName(name) && getFromCache(MocapPlayerNameHandling.IGNORE_CASING, name, true) == null
		*///?}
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
		//? if >=1.21.10 {
		Multimap<String, Property> multimap = HashMultimap.create();
		if (skin != null) { multimap.put(skin.name(), skin); }
		if (customSkin != null) { multimap.put(customSkin.name(), customSkin); }

		return new GameProfile(UUID.randomUUID(), name, new PropertyMap(multimap));
		//?} elif <1.20.2 {
		/*GameProfile profile = new GameProfile(UUID.randomUUID(), name);
		if (skin != null) { profile.getProperties().put(skin.getName(), skin); }
		if (customSkin != null) { profile.getProperties().put(customSkin.getName(), customSkin); }
		return profile;
		*///?} elif >=1.20.2 && <1.21.10 {
		/*GameProfile profile = new GameProfile(UUID.randomUUID(), name);
		if (skin != null) { profile.getProperties().put(skin.name(), skin); }
		if (customSkin != null) { profile.getProperties().put(customSkin.name(), customSkin); }
		return profile;
		*///?}
	}

	public static void clearCache()
	{
		cache.clear();
		cacheInsensitive.clear();
		diskCache.clear();
	}

	//? if >=1.20.2 {
	private static URL constantURL(String url)
	//?} elif <1.20.2 {
	/*/^* Authlib of this version can only send requests with an access token. Returns null if there is no such player. ^/
	private static @Nullable JsonObject download(String url) throws IOException, RateLimitedException
	*///?}
	{
		//? if >=1.20.2 {
		try { return URI.create(url).toURL(); }
		catch (MalformedURLException e) { throw new IllegalArgumentException("Invalid URL: " + url, e); }
		//?} elif <1.20.2 {
		/*HttpURLConnection connection = (HttpURLConnection)URI.create(url).toURL().openConnection();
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
		*///?}
	}

	//? if >=1.21.10 {
	private static NameAndIdResult fetchNameAndId(Services services, String playerName)
	//?} elif <1.21.10 {
	/*private static NameAndIdResult fetchNameAndId(GameProfileRepository profileRepository, String playerName)
	*///?}
	{
		if (Settings.USE_AUTHLIB_SERVICES.val)
		{
			//? if >=1.21.10 {
			return new NameAndIdResult(services.profileRepository().findProfileByName(playerName).orElse(null));
			//?} elif <1.20.2 {
			/*ProfileLookup profileLookup = new ProfileLookup();
			profileRepository.findProfilesByNames(new String[]{playerName}, Agent.MINECRAFT, profileLookup);
			return new NameAndIdResult(profileLookup.profile);
			*///?} elif >=1.20.2 && <1.21.5 {
			/*ProfileLookup profileLookup = new ProfileLookup();
			profileRepository.findProfilesByNames(new String[]{playerName}, profileLookup);
			return new NameAndIdResult(profileLookup.profile);
			*///?} elif >=1.21.5 && <1.21.10 {
			/*return new NameAndIdResult(profileRepository.findProfileByName(playerName).orElse(null));
			*///?}
		}

		try
		{
			//? if >=1.21.10 {
			return new NameAndIdResult(client.get(
					constantURL("https://api.mojang.com/users/profiles/minecraft/" + playerName.toLowerCase(Locale.ROOT)),
					NameAndId.class));
			//?} elif <1.20.2 {
			/*JsonObject json = download("https://api.mojang.com/users/profiles/minecraft/" + playerName.toLowerCase(Locale.ROOT));
			return new NameAndIdResult(json != null
					? new GameProfile(UUIDTypeAdapter.fromString(json.get("id").getAsString()), json.get("name").getAsString()) : null);
			*///?} elif >=1.20.2 && <1.21.10 {
			/*return new NameAndIdResult(client.get(
					constantURL("https://api.mojang.com/users/profiles/minecraft/" + playerName.toLowerCase(Locale.ROOT)),
					GameProfile.class));
			*///?}
		}
		//? if >=1.20.2 {
		catch (MinecraftClientException e)
		{
			boolean rateLimited = (e instanceof MinecraftClientHttpException httpException && httpException.getStatus() == 429);
			return new NameAndIdResult(null, rateLimited);
		}
		//?} elif <1.20.2 {
		/*catch (RateLimitedException e) { return new NameAndIdResult(null, true); }
		catch (IOException | RuntimeException e) { return new NameAndIdResult(null); }
		*///?}
	}

	//? if >=1.21.10 {
	private static Profile fetchFullProfile(Services services, NameAndId nameAndId)
	//?} elif <1.21.10 {
	/*private static Profile fetchFullProfile(MinecraftSessionService sessionService, GameProfile nameAndId)
	*///?}
	{
		if (Settings.USE_AUTHLIB_SERVICES.val)
		{
			//? if >=1.21.10 {
			ProfileResult result = services.sessionService().fetchProfile(nameAndId.id(), true);

			return result != null
					? Profile.withSkin(nameAndId.name(), services.sessionService().getPackedTextures(result.profile()))
					: Profile.withoutSkin(nameAndId.name());
			//?} elif <1.20.2 {
			/*GameProfile profile = sessionService.fillProfileProperties(new GameProfile(nameAndId.getId(), nameAndId.getName()), true);
			return Profile.withSkin(nameAndId.getName(), Iterables.getFirst(profile.getProperties().get("textures"), null));
			*///?} elif =1.20.2 {
			/*ProfileResult result = sessionService.fetchProfile(nameAndId.getId(), true);

			return result != null
					? Profile.withSkin(nameAndId.getName(), Iterables.getFirst(result.profile().getProperties().get("textures"), null))
					: Profile.withoutSkin(nameAndId.getName());
			*///?} elif >=1.20.4 && <1.21.10 {
			/*ProfileResult result = sessionService.fetchProfile(nameAndId.getId(), true);

			return result != null
					? Profile.withSkin(nameAndId.getName(), sessionService.getPackedTextures(result.profile()))
					: Profile.withoutSkin(nameAndId.getName());
			*///?}
		}

		try
		{
			//? if >=1.21.10 {
			MinecraftProfilePropertiesResponse response = client.get(
					constantURL("https://sessionserver.mojang.com/session/minecraft/profile/"
							+ UndashedUuid.toString(nameAndId.id()) + "?unsigned=false"),
					MinecraftProfilePropertiesResponse.class);
			//?} elif <1.20.2 {
			/*JsonObject json = download("https://sessionserver.mojang.com/session/minecraft/profile/"
					+ UUIDTypeAdapter.fromUUID(nameAndId.getId()) + "?unsigned=false");
			if (json != null)
			{
				for (JsonElement element : json.getAsJsonArray("properties"))
				{
					JsonObject property = element.getAsJsonObject();
					if (!property.get("name").getAsString().equals("textures")) { continue; }
			*///?} elif >=1.20.2 && <1.21.10 {
			/*MinecraftProfilePropertiesResponse response = client.get(
					constantURL("https://sessionserver.mojang.com/session/minecraft/profile/"
							+ UndashedUuid.toString(nameAndId.getId()) + "?unsigned=false"),
					MinecraftProfilePropertiesResponse.class);
			*///?}

			//? if >=1.21.10 {
			return response != null
					? Profile.withSkin(nameAndId.name(), Iterables.getFirst(response.properties().get("textures"), null))
					: Profile.withoutSkin(nameAndId.name());

			//?} elif <1.20.2 {
					/*String signature = property.has("signature") ? property.get("signature").getAsString() : null;
					return Profile.withSkin(nameAndId.getName(), new Property("textures", property.get("value").getAsString(), signature));
				}
			}
			*///?} elif >=1.20.2 && <1.21.10 {
			/*return response != null
					? Profile.withSkin(nameAndId.getName(), Iterables.getFirst(response.properties().get("textures"), null))
					: Profile.withoutSkin(nameAndId.getName());

			*///?}
		}
		//? if >=1.21.10 {
		catch (MinecraftClientException e)
		{
			boolean rateLimited = (e instanceof MinecraftClientHttpException httpException && httpException.getStatus() == 429);
			return rateLimited ? Profile.rateLimited(nameAndId.name()) : Profile.withoutSkin(nameAndId.name());
		}
		//?} elif <1.20.2 {
		/*catch (RateLimitedException e) { return Profile.rateLimited(nameAndId.getName()); }
		catch (IOException | RuntimeException ignored) {}
		return Profile.withoutSkin(nameAndId.getName());
		*///?} elif >=1.20.2 && <1.21.10 {
		/*catch (MinecraftClientException e)
		{
			boolean rateLimited = (e instanceof MinecraftClientHttpException httpException && httpException.getStatus() == 429);
			return rateLimited ? Profile.rateLimited(nameAndId.getName()) : Profile.withoutSkin(nameAndId.getName());
		}
		*///?}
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

	//? if >=1.21.10 {
	private record NameAndIdResult(@Nullable NameAndId val, boolean rateLimited)
	//?} elif <1.20.2 {
	/*private static class RateLimitedException extends Exception {}

	private record NameAndIdResult(@Nullable GameProfile val, boolean rateLimited)
	*///?} elif >=1.20.2 && <1.21.10 {
	/*private record NameAndIdResult(@Nullable GameProfile val, boolean rateLimited)
	*///?}
	{
		//? if >=1.21.10 {
		public NameAndIdResult(@Nullable NameAndId val)
		//?} elif <1.21.10 {
		/*public NameAndIdResult(@Nullable GameProfile val)
		*///?}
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

		//? if >=1.21.10 {
		private static Profile fromPartialFetch(NameAndId nameAndId)
		//?} elif <1.21.10 {
		/*private static Profile fromPartialFetch(GameProfile nameAndId)
		*///?}
		{
			//? if >=1.21.10 {
			return new Profile(nameAndId.name(), null, false, true);
			//?} elif <1.21.10 {
			/*return new Profile(nameAndId.getName(), null, false, true);
			*///?}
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
//? if <1.20.2 {
/*
	private static class ProfileLookup implements ProfileLookupCallback
	{
		public @Nullable GameProfile profile = null;

		@Override public void onProfileLookupSucceeded(GameProfile profile)
		{
			this.profile = profile;
		}

		@Override public void onProfileLookupFailed(GameProfile profile, Exception exception) {}
	}
*///?} elif >=1.20.2 && <1.21.5 {
/*
	private static class ProfileLookup implements ProfileLookupCallback
	{
		public @Nullable GameProfile profile = null;

		@Override public void onProfileLookupSucceeded(GameProfile profile)
		{
			this.profile = profile;
		}

		@Override public void onProfileLookupFailed(String profileName, Exception exception) {}
	}
*///?}
}
