package net.mt1006.mocap;

import net.minecraft.server.level.ServerPlayer;
import net.mt1006.mocap.network.MocapPacketC2S;
import net.mt1006.mocap.network.MocapPacketS2C;

public interface MocapModLoaderInterface
{
	String getLoaderName();
	String getModVersion();

		void sendPacketToClient(ServerPlayer player, MocapPacketS2C packet);
	void sendPacketToServer(MocapPacketC2S packet);
	
	java.io.File getConfigDirectory();
	/** Creates command requirement; it has to be a predicate type known by the game or the loader, custom lambdas aren't allowed since 26.4. */
	java.util.function.Predicate<net.minecraft.commands.CommandSourceStack> requirePermission(String permission, net.minecraft.server.permissions.PermissionLevel defaultLevel);
}
