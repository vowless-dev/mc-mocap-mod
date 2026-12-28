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
	
	/** Creates command requirement; it has to be a predicate type known by the game or the loader, custom lambdas aren't allowed since 26.4. */
	//? if >=26.4 {
	java.util.function.Predicate<net.minecraft.commands.CommandSourceStack> requirePermission(String permission, net.minecraft.server.permissions.PermissionLevel defaultLevel);

	/** The same as above, but it also passes when the supplier returns true. */
	java.util.function.Predicate<net.minecraft.commands.CommandSourceStack> requirePermissionOr(String permission,
			net.minecraft.server.permissions.PermissionLevel defaultLevel, java.util.function.BooleanSupplier allowAnyway);
	//?} elif <1.21.11 {
	/*java.util.function.Predicate<net.minecraft.commands.CommandSourceStack> requirePermission(String permission, int defaultLevel);
	*///?} elif >=1.21.11 && <26.4 {
	/*java.util.function.Predicate<net.minecraft.commands.CommandSourceStack> requirePermission(String permission, net.minecraft.server.permissions.PermissionLevel defaultLevel);
	*///?}
}
