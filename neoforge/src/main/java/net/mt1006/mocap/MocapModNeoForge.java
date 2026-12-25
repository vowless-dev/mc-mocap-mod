package net.mt1006.mocap;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionProviderCheck;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.PermissionLevel;
import net.mt1006.mocap.neoforge.client.MocapClientNeoForge;
import net.mt1006.mocap.network.MocapPacketC2S;
import net.mt1006.mocap.network.MocapPacketS2C;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

@Mod(MocapMod.MOD_ID)
public class MocapModNeoForge implements MocapModLoaderInterface
{
	public static final boolean isDedicatedServer = FMLEnvironment.getDist().isDedicatedServer();
	private final @Nullable ModContainer modContainer;

	public MocapModNeoForge(IEventBus eventBus)
	{
		ModContainer modContainer = ModLoadingContext.get().getActiveContainer();
		this.modContainer = modContainer.getModId().equals("minecraft") ? null : modContainer;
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
		PacketDistributor.sendToPlayer(player, packet);
	}

	@Override public void sendPacketToServer(MocapPacketC2S packet)
	{
		ClientPacketDistributor.sendToServer(packet);
	}

	@Override public Predicate<CommandSourceStack> requirePermission(String permission, PermissionLevel defaultLevel)
	{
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
	}
}
