package net.mt1006.mocap.mixin;

import org.spongepowered.asm.mixin.Unique;
import com.mojang.authlib.properties.Property;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.mt1006.mocap.mocap.playing.skins.CustomClientSkinManager;
import net.mt1006.mocap.mocap.playing.skins.CustomServerSkinManager;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin
{
	@Shadow protected abstract @Nullable PlayerInfo getPlayerInfo();

	@Inject(method = "getSkinTextureLocation", at = @At(value = "HEAD"), cancellable = true)
	private void atGetSkinTextureLocation(CallbackInfoReturnable<ResourceLocation> cir)
	{
		ResourceLocation id = mocap_getCustomSkin();
		if (id != null) { cir.setReturnValue(id); }
	}

	@Inject(method = "getModelName", at = @At(value = "HEAD"), cancellable = true)
	private void atGetModelName(CallbackInfoReturnable<String> cir)
	{
		ResourceLocation id = mocap_getCustomSkin();
		if (id != null) { cir.setReturnValue(CustomClientSkinManager.isSlimSkin(id) ? "slim" : "default"); }
	}

	@Unique private @Nullable ResourceLocation mocap_getCustomSkin()
	{
		PlayerInfo playerInfo = getPlayerInfo();
		if (playerInfo == null) { return null; }

		Collection<Property> properties = playerInfo.getProfile().getProperties().get(CustomServerSkinManager.PROPERTY_ID);
		return !properties.isEmpty() ? CustomClientSkinManager.get(properties.iterator().next().getValue()) : null;
	}
}
