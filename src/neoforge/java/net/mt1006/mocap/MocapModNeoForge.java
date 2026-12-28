package net.mt1006.mocap;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
//? if >=26.4 {
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionProviderCheck;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.PermissionLevel;
//?} elif <1.20.4 {
/*import net.mt1006.mocap.neoforge.PacketHandler;
*///?} elif >=1.21.11 && <26.4 {
/*import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
*///?}
import net.mt1006.mocap.neoforge.client.MocapClientNeoForge;
import net.mt1006.mocap.network.MocapPacketC2S;
import net.mt1006.mocap.network.MocapPacketS2C;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
//? if >=1.21.8 {
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.PacketDistributor;
//?} elif >=1.20.4 && <1.21.8 {
/*import net.neoforged.neoforge.network.PacketDistributor;
*///?}
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

@Mod(MocapMod.MOD_ID)
public class MocapModNeoForge implements MocapModLoaderInterface
{
	//? if >=1.21.10 {
	public static final boolean isDedicatedServer = FMLEnvironment.getDist().isDedicatedServer();
	//?} elif <1.21.10 {
	/*public static final boolean isDedicatedServer = FMLEnvironment.dist.isDedicatedServer();
	*///?}
	private final @Nullable ModContainer modContainer;

	public MocapModNeoForge(IEventBus eventBus)
	{
		ModContainer modContainer = ModLoadingContext.get().getActiveContainer();
		this.modContainer = modContainer.getModId().equals("minecraft") ? null : modContainer;
		//? if <1.20.4 {
		/*PacketHandler.register();
		*///?}
		MocapMod.init(isDedicatedServer, this);
		MocapMod.postInit();
		if (!isDedicatedServer) { MocapClientNeoForge.init(eventBus); }
	}

	@Override public String getLoaderName()
	{
		return "NeoForge";
	}

	@Override public String getModVersion()
	{
		return modContainer != null ? modContainer.getModInfo().getVersion().toString() : "[unknown]";
	}

	@Override public void sendPacketToClient(ServerPlayer player, MocapPacketS2C packet)
	{
		//? if >=1.20.6 {
		PacketDistributor.sendToPlayer(player, packet);
		//?} elif <1.20.4 {
		/*PacketHandler.sendToClient(player, packet);
		*///?} elif =1.20.4 {
		/*PacketDistributor.PLAYER.with(player).send(packet);
		*///?}
	}

	@Override public void sendPacketToServer(MocapPacketC2S packet)
	{
		//? if >=1.21.8 {
		ClientPacketDistributor.sendToServer(packet);
		//?} elif <1.20.4 {
		/*PacketHandler.CHANNEL.sendToServer(packet);
		*///?} elif =1.20.4 {
		/*PacketDistributor.SERVER.noArg().send(packet);
		*///?} elif >=1.20.6 && <1.21.8 {
		/*PacketDistributor.sendToServer(packet);
		*///?}
	}

	//? if >=1.21.11 {
	@Override public Predicate<CommandSourceStack> requirePermission(String permission, PermissionLevel defaultLevel)
	//?} elif <1.21.11 {
	/*@Override public Predicate<CommandSourceStack> requirePermission(String permission, int defaultLevel)
	*///?}
	{
		//? if >=26.4 {
		return requirePermissionOr(permission, defaultLevel, () -> false);
	}

	@Override public Predicate<CommandSourceStack> requirePermissionOr(String permission, PermissionLevel defaultLevel, java.util.function.BooleanSupplier allowAnyway)
	{
		return new PermissionProviderCheck<>(new LevelCheck(new Permission.HasCommandLevel(defaultLevel), allowAnyway));
	}

	private record LevelCheck(Permission permission, java.util.function.BooleanSupplier allowAnyway) implements PermissionCheck
	{
		@Override public boolean check(PermissionSet permissions)
		{
			return allowAnyway.getAsBoolean() || permissions.hasPermission(permission);
		}

		@Override public com.mojang.serialization.MapCodec<? extends PermissionCheck> codec()
		{
			return new PermissionCheck.Require(permission).codec(); // only used to describe commands
		}
		//?} elif <1.21.11 {
		/*return (source) -> source.hasPermission(defaultLevel);
		*///?} elif >=1.21.11 && <26.4 {
		/*return (source) -> source.permissions().hasPermission(new Permission.HasCommandLevel(defaultLevel));
		*///?}
	}
}
