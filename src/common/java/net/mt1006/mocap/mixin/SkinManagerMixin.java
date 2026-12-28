//? if <1.20.2 {
/*package net.mt1006.mocap.mixin;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.resources.SkinManager;
import net.mt1006.mocap.mocap.playing.skins.CustomServerSkinManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkinManager.class)
public abstract class SkinManagerMixin
{
	// it removes all properties of profiles without a downloaded skin, including the one with skin from a file
	@Inject(method = "registerSkins", at = @At("HEAD"), cancellable = true)
	private void atRegisterSkins(GameProfile profile, SkinManager.SkinTextureCallback callback, boolean requireSecure, CallbackInfo ci)
	{
		if (profile.getProperties().containsKey(CustomServerSkinManager.PROPERTY_ID)
				&& !profile.getProperties().containsKey("textures")) { ci.cancel(); }
	}
}

*///?}