//? if <1.20.2 {
/*package net.mt1006.mocap;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.mt1006.mocap.neoforge.PacketHandler;
import net.mt1006.mocap.neoforge.client.MocapClientNeoForge;
import net.mt1006.mocap.network.MocapPacketC2S;
import net.mt1006.mocap.network.MocapPacketS2C;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

@Mod(MocapMod.MOD_ID)
public class MocapModNeoForge implements MocapModLoaderInterface
{
	public static final boolean isDedicatedServer = FMLEnvironment.dist.isDedicatedServer();
	private final @Nullable ModContainer modContainer;

	public MocapModNeoForge()
	{
		IEventBus eventBus = FMLJavaModLoadingContext.get().getModEventBus();
		ModContainer modContainer = ModLoadingContext.get().getActiveContainer();
		this.modContainer = modContainer.getModId().equals("minecraft") ? null : modContainer;
		PacketHandler.register();
		MocapMod.init(isDedicatedServer, this);
		MocapMod.postInit();
		if (!isDedicatedServer) { MocapClientNeoForge.init(eventBus); }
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
		PacketHandler.CHANNEL.sendToServer(packet);
	}

	@Override public Predicate<CommandSourceStack> requirePermission(String permission, int defaultLevel)
	{
		return (source) -> source.hasPermission(defaultLevel);
	}
}

*///?}