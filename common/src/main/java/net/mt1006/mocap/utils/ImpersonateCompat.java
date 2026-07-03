package net.mt1006.mocap.utils;

import com.mojang.authlib.GameProfile;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.mt1006.mocap.MocapMod;

import java.lang.reflect.Method;
import java.util.Optional;

public final class ImpersonateCompat {
	private static boolean active = false;
	private static Method getMethod;
	private static Method getEditedProfileMethod;
	private static Method nameMethod;

	static {
		try {
			Class<?> impersonator = Class.forName("org.ladysnake.impersonate.Impersonator");
			getMethod = impersonator.getMethod("get", Player.class);
			getEditedProfileMethod = impersonator.getMethod("getEditedProfile");
			nameMethod = Class.forName("com.mojang.authlib.GameProfile").getMethod("name");
			active = true;
		} catch (Throwable ignored) {}
	}

	public static String getShownName(Player player) {
		if (active) {
			try {
				Object instance = getMethod.invoke(null, player);
				if (instance != null) {
					Object profile = getEditedProfileMethod.invoke(instance);
					if (profile != null) {
						Object name = nameMethod.invoke(profile);
						if (name != null) return name.toString();
					}
				}
			} catch (Throwable ignored) {}
		}
		if (player instanceof ServerPlayer spe) {
			GameProfile gp = spe.getGameProfile();
			if (gp != null && gp.name() != null) return gp.name();
		}
		return player.getName().getString();
	}

	public static Optional<GameProfile> getEditedProfile(Player player) {
		if (active) {
			try {
				Object instance = getMethod.invoke(null, player);
				if (instance != null) {
					Object profile = getEditedProfileMethod.invoke(instance);
					if (profile != null) {
						return Optional.of((GameProfile) profile);
					}
				}
			} catch (Throwable ignored) {}
		}
		return Optional.empty();
	}
}