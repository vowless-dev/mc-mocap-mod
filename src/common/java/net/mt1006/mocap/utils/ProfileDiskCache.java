package net.mt1006.mocap.utils;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.properties.Property;
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.mocap.files.Files;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Keeps player skins between game restarts, as Mojang servers limit number of requests. */
class ProfileDiskCache
{
	private static final long MAX_AGE_MS = 7L * 24 * 60 * 60 * 1000;
	private static final int MAX_SIZE = 4096;
	record Entry(String name, String skin, @Nullable String signature, long time)
	{
		Property toProperty() { return new Property("textures", skin, signature); }
	}

	private final Map<String, Entry> map = new HashMap<>();
	private @Nullable File loadedFrom = null;

	/** Outdated entries should be only used when downloading a new one isn't possible. */
	synchronized @Nullable Entry get(String name, boolean allowOutdated)
	{
		load();
		Entry entry = map.get(name.toLowerCase(Locale.ROOT));
		return entry != null && (allowOutdated || System.currentTimeMillis() - entry.time < MAX_AGE_MS) ? entry : null;
	}

	synchronized void put(String name, Property skin)
	{
		load();
		if (map.size() >= MAX_SIZE) { map.clear(); }
		//? if >=1.20.2 {
		map.put(name.toLowerCase(Locale.ROOT), new Entry(name, skin.value(), skin.signature(), System.currentTimeMillis()));
		//?} elif <1.20.2 {
		/*map.put(name.toLowerCase(Locale.ROOT), new Entry(name, skin.getValue(), skin.getSignature(), System.currentTimeMillis()));
		*///?}
		save();
	}

	synchronized void clear()
	{
		load();
		map.clear();
		save();
	}

	private void load()
	{
		File file = Files.getProfileCacheFile();
		if (file == null || file.equals(loadedFrom)) { return; }
		loadedFrom = file;
		map.clear();
		if (!file.isFile()) { return; }

		try
		{
			String str = java.nio.file.Files.readString(file.toPath(), StandardCharsets.UTF_8);
			for (Map.Entry<String, com.google.gson.JsonElement> element : new JsonParser().parse(str).getAsJsonObject().entrySet())
			{
				JsonObject json = element.getValue().getAsJsonObject();
				map.put(element.getKey(), new Entry(json.get("name").getAsString(), json.get("skin").getAsString(),
						json.has("signature") ? json.get("signature").getAsString() : null, json.get("time").getAsLong()));
			}
		}
		catch (Exception e) { MocapMod.LOGGER.warn("Failed to load profile cache: {}", e.toString()); }
	}

	private void save()
	{
		if (loadedFrom == null) { return; }

		JsonObject json = new JsonObject();
		map.forEach((key, entry) ->
		{
			JsonObject object = new JsonObject();
			object.addProperty("name", entry.name);
			object.addProperty("skin", entry.skin);
			if (entry.signature != null) { object.addProperty("signature", entry.signature); }
			object.addProperty("time", entry.time);
			json.add(key, object);
		});

		try { java.nio.file.Files.writeString(loadedFrom.toPath(), new Gson().toJson(json), StandardCharsets.UTF_8); }
		catch (Exception e) { MocapMod.LOGGER.warn("Failed to save profile cache: {}", e.toString()); }
	}
}
