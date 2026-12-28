package net.mt1006.mocap.mixin;

//? if <1.20.2 {
/*import org.spongepowered.asm.mixin.Unique;
*///?}
import com.mojang.authlib.properties.Property;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
//? if >=1.21.10 {
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
//?} elif <1.20.2 {
/*import net.minecraft.resources.ResourceLocation;
*///?} elif >=1.20.2 && <1.21.10 {
/*import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
*///?}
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

	//? if >=1.20.2 {
	@Inject(method = "getSkin", at = @At(value = "HEAD"), cancellable = true)
	private void atGetSkinTextureLocation(CallbackInfoReturnable<PlayerSkin> cir)
	//?} elif <1.20.2 {
	/*@Inject(method = "getSkinTextureLocation", at = @At(value = "HEAD"), cancellable = true)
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
	*///?}
	{
		PlayerInfo playerInfo = getPlayerInfo();
		//? if >=1.20.2 {
		if (playerInfo == null) { return; }
		//?} elif <1.20.2 {
		/*if (playerInfo == null) { return null; }
		*///?}

		//? if >=1.21.10 {
		Collection<Property> properties = playerInfo.getProfile().properties().get(CustomServerSkinManager.PROPERTY_ID);
		if (properties.isEmpty()) { return; }

		ClientAsset.Texture skinTexture = CustomClientSkinManager.get(properties.iterator().next().value());
		if (skinTexture == null) { return; }

		PlayerSkin playerSkin = playerInfo.getSkin();

		cir.setReturnValue(new PlayerSkin(skinTexture, playerSkin.cape(), playerSkin.elytra(),
				CustomClientSkinManager.isSlimSkin(skinTexture) ? PlayerModelType.SLIM : PlayerModelType.WIDE,
				playerSkin.secure()));
		cir.cancel();
		//?} elif <1.20.2 {
		/*Collection<Property> properties = playerInfo.getProfile().getProperties().get(CustomServerSkinManager.PROPERTY_ID);
		return !properties.isEmpty() ? CustomClientSkinManager.get(properties.iterator().next().getValue()) : null;
		*///?} elif >=1.20.2 && <1.21.10 {
		/*Collection<Property> properties = playerInfo.getProfile().getProperties().get(CustomServerSkinManager.PROPERTY_ID);
		if (properties.isEmpty()) { return; }

		ResourceLocation id = CustomClientSkinManager.get(properties.iterator().next().value());
		if (id == null) { return; }

		PlayerSkin playerSkin = playerInfo.getSkin();

		cir.setReturnValue(new PlayerSkin(id,
				playerSkin.textureUrl(), playerSkin.capeTexture(), playerSkin.elytraTexture(),
				CustomClientSkinManager.isSlimSkin(id) ? PlayerSkin.Model.SLIM : PlayerSkin.Model.WIDE,
				playerSkin.secure()));
		cir.cancel();
		*///?}
	}
}
