package net.mt1006.mocap;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.PermissionProviderCheck;
import net.minecraft.server.permissions.PermissionSet;
import net.mt1006.mocap.forge.PacketHandler;
import net.mt1006.mocap.forge.client.MocapClientForge;
import net.mt1006.mocap.network.MocapPacketC2S;
import net.mt1006.mocap.network.MocapPacketS2C;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

@Mod(MocapMod.MOD_ID)
public class MocapModForge implements MocapModLoaderInterface
{
	public static final boolean isDedicatedServer = FMLEnvironment.dist.isDedicatedServer();
	private final @Nullable ModContainer modContainer;

	public MocapModForge(FMLJavaModLoadingContext context)
	{
		this.modContainer = context.getContainer();
		PacketHandler.register();
		MocapMod.init(isDedicatedServer, this);
		MocapMod.postInit();
		if (!isDedicatedServer) { MocapClientForge.init(); }
	}

	@Override public String getLoaderName()
	{
		return "Forge";
	}

	@Override public String getModVersion()
	{
		return modContainer != null ? modContainer.getModInfo().getVersion().toString() : "[unknown]";
	}

	@Override public void sendPacketToClient(ServerPlayer player, MocapPacketS2C packet)
	{
		PacketHandler.sendToClient(player, packet);
	}

	@Override public void sendPacketToServer(MocapPacketC2S packet)
	{
		PacketHandler.sendToServer(packet);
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
