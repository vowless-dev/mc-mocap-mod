package net.mt1006.mocap.mocap.playing.skins;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.datafixers.util.Pair;
import net.minecraft.client.Minecraft;
//? if >=26.4 {
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
//?} elif <1.21.10 {
/*import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
*///?} elif =1.21.10 {
/*import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.ResourceLocation;
*///?} elif >=1.21.11 && <26.4 {
/*import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
*///?}
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.mocap.files.Files;
import net.mt1006.mocap.network.MocapPacketC2S;
import net.mt1006.mocap.utils.Utils;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
//? if >=26.4 {
import java.util.HashMap;
import java.util.Map;
//?}

public class CustomClientSkinManager
{
	public static final int MAX_ACCEPTED_FILE_SIZE = 20 * (1 << 20);
	private static final String SKIN_RES_PREFIX = "custom_skin/";
	private static final String SLIM_SKIN_RES_PREFIX = SKIN_RES_PREFIX + Files.SLIM_SKIN_PREFIX;
	private static final ClientSkinCache cache = new ClientSkinCache();
	//? if >=26.4 {
	private static final Map<Identifier, TextureResources> textures = new HashMap<>();
	//?}

	//? if >=1.21.10 {
	public static @Nullable ClientAsset.Texture get(@Nullable String name)
	//?} elif <1.21.10 {
	/*public static @Nullable ResourceLocation get(@Nullable String name)
	*///?}
	{
		if (name == null) { return null; }

		//? if >=1.21.10 {
		ClientAsset.ResourceTexture skin = cache.get(name);
		//?} elif <1.21.10 {
		/*ResourceLocation skin = cache.get(name);
		*///?}
		if (skin == null)
		{
			cache.setWaitingForSkin(name);
			MocapPacketC2S.sendRequestCustomSkin(name);
			return null;
		}
		else if (skin == ClientSkinCache.WAITING_FOR_SKIN)
		{
			return null;
		}
		else
		{
			return skin;
		}
	}

	public static void register(Pair<String, byte[]> customSkinData)
	{
		String name = customSkinData.getFirst();
		byte[] array = customSkinData.getSecond();

		//? if >=1.21.10 {
		ClientAsset.ResourceTexture skin = cache.get(name);
		//?} elif <1.21.10 {
		/*ResourceLocation skin = cache.get(name);
		*///?}
		if (skin != ClientSkinCache.WAITING_FOR_SKIN) { return; }

		if (array.length > MAX_ACCEPTED_FILE_SIZE)
		{
			MocapMod.LOGGER.warn("Rejecting to accept custom skin file - bigger than {} MiB!",
					MAX_ACCEPTED_FILE_SIZE / (1 << 20));
			return;
		}

		try
		{
			NativeImage nativeImage;
			try
			{
				nativeImage = NativeImage.read(array);
			}
			catch (IOException e)
			{
				Utils.exception(e, "Failed to load skin texture into buffer!");
				return;
			}

			if (nativeImage.getWidth() > 4096 || nativeImage.getHeight() > 4096)
			{
				MocapMod.LOGGER.warn("Custom skin texture too big!");
				return;
			}

			//? if >=26.4 {
			Identifier id = idFromName(name);
			try (nativeImage)
			{
				TextureResources texture = TextureResources.from2dImage(id::toString, nativeImage);
				Minecraft.getInstance().getTextureManager().registerProvider(id, new ExternalTextureProvider(texture));

				// external providers don't own their texture, so it has to be released here
				TextureResources previousTexture = textures.put(id, texture);
				if (previousTexture != null) { previousTexture.close(); }

				cache.setLoaded(name, nativeImage.getWidth(), nativeImage.getHeight());
			}
			//?} elif <1.21.5 {
			/*ResourceLocation id = idFromName(name);
			Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(nativeImage));
			cache.setLoaded(name, nativeImage.getWidth(), nativeImage.getHeight());
			*///?} elif >=1.21.5 && <1.21.11 {
			/*ResourceLocation id = idFromName(name);
			Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(id::toString, nativeImage));
			cache.setLoaded(name, nativeImage.getWidth(), nativeImage.getHeight());
			*///?} elif >=1.21.11 && <26.4 {
			/*Identifier id = idFromName(name);
			Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(id::toString, nativeImage));
			cache.setLoaded(name, nativeImage.getWidth(), nativeImage.getHeight());
			*///?}
		}
		catch (Exception e) { Utils.exception(e, "Failed to read skin texture!"); }
	}

	public static void clearCache()
	{
		cache.clear();
	}

	//? if >=1.21.10 {
	public static boolean isSlimSkin(ClientAsset.Texture texture)
	//?} elif <1.21.10 {
	/*public static boolean isSlimSkin(ResourceLocation res)
	*///?}
	{
		//? if >=1.21.10 {
		return texture.texturePath().getPath().startsWith(SLIM_SKIN_RES_PREFIX);
		//?} elif <1.21.10 {
		/*return res.getPath().startsWith(SLIM_SKIN_RES_PREFIX);
		*///?}
	}

	//? if >=1.21.11 {
	public static Identifier idFromName(String name)
	//?} elif <1.21.11 {
	/*public static ResourceLocation idFromName(String name)
	*///?}
	{
		//? if >=1.21.11 {
		return Identifier.fromNamespaceAndPath(MocapMod.MOD_ID, SKIN_RES_PREFIX + name);
		//?} elif <1.21.1 {
		/*return new ResourceLocation(MocapMod.MOD_ID, SKIN_RES_PREFIX + name);
		*///?} elif >=1.21.1 && <1.21.11 {
		/*return ResourceLocation.fromNamespaceAndPath(MocapMod.MOD_ID, SKIN_RES_PREFIX + name);
		*///?}
	}
}
