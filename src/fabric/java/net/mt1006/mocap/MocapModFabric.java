package net.mt1006.mocap;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
//? if >=1.21.1 {
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
//?}
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
//? if >=26.1 {
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
//?}
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.commands.CommandSourceStack;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//?}
import net.minecraft.server.level.ServerPlayer;
//? if >=26.1 {
import net.minecraft.server.permissions.PermissionLevel;
//?} elif =1.21.11 {
/*import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
*///?}
import net.mt1006.mocap.command.commands.MocapCommand;
import net.mt1006.mocap.events.LifecycleEvent;
import net.mt1006.mocap.events.ServerTickEvent;
import net.mt1006.mocap.fabric.PacketHandler;
import net.mt1006.mocap.fabric.events.*;
import net.mt1006.mocap.network.MocapPacketC2S;
import net.mt1006.mocap.network.MocapPacketS2C;

import java.util.Optional;
import java.util.function.Predicate;

public class MocapModFabric implements ModInitializer, MocapModLoaderInterface
{
	private static final FabricLoader FABRIC_LOADER = FabricLoader.getInstance();
	public static final boolean isDedicatedServer = FABRIC_LOADER.getEnvironmentType() == EnvType.SERVER;

	@Override public void onInitialize()
	{
		MocapMod.init(isDedicatedServer, this);

		PlayerBlockBreakEvents.BEFORE.register(BlockInteractionFabricEvent::onBlockBreak);
		UseBlockCallback.EVENT.register(BlockInteractionFabricEvent::onRightClickBlock);

		//? if >=1.21.1 {
		ServerLivingEntityEvents.AFTER_DAMAGE.register(EntityFabricEvent::onEntityHurt);
		//?}
		ServerPlayerEvents.AFTER_RESPAWN.register(EntityFabricEvent::onPlayerRespawn);
		ServerTickEvents.END_SERVER_TICK.register((server) -> ServerTickEvent.onEndTick());
		ServerLifecycleEvents.SERVER_STARTED.register(LifecycleEvent::onServerStart);
		ServerLifecycleEvents.SERVER_STOPPING.register(LifecycleEvent::onServerStop);
		ServerPlayConnectionEvents.JOIN.register(PlayerConnectionFabricEvent::onPlayerJoin);
		ServerPlayConnectionEvents.DISCONNECT.register(PlayerConnectionFabricEvent::onPlayerLeave);
		ServerMessageEvents.CHAT_MESSAGE.register(ChatFabricEvent::onChatMessage);

		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment)
				-> MocapCommand.register(dispatcher, registryAccess));
		PacketHandler.register();
		MocapMod.postInit();
	}

	@Override public String getLoaderName()
	{
		return "Fabric";
	}

	@Override public String getModVersion()
	{
		Optional<ModContainer> modContainer = FABRIC_LOADER.getModContainer(MocapMod.MOD_ID);
		return modContainer.isPresent() ? modContainer.get().getMetadata().getVersion().getFriendlyString() : "[unknown]";
	}

	@Override public void sendPacketToClient(ServerPlayer player, MocapPacketS2C packet)
	{
		//? if >=1.20.6 {
		ServerPlayNetworking.send(player, packet);
		//?} elif <1.20.2 {
		/*ServerPlayNetworking.send(player, MocapPacketS2C.ID, PacketHandler.toBuffer(packet));
		*///?} elif >=1.20.2 && <1.20.6 {
		/*ServerPlayNetworking.send(player, packet.id(), PacketHandler.toBuffer(packet));
		*///?}
	}

		@Override public void sendPacketToServer(MocapPacketC2S packet)
	{
		//? if >=1.20.6 {
		ClientPlayNetworking.send(packet);
		//?} elif <1.20.2 {
		/*ClientPlayNetworking.send(MocapPacketC2S.ID, PacketHandler.toBuffer(packet));
		*///?} elif >=1.20.2 && <1.20.6 {
		/*ClientPlayNetworking.send(packet.id(), PacketHandler.toBuffer(packet));
		*///?}
	}
	
	//? if >=26.4 {
	@Override public Predicate<CommandSourceStack> requirePermissionOr(String permission, PermissionLevel defaultLevel, java.util.function.BooleanSupplier allowAnyway)
	{
		Identifier id = Identifier.fromNamespaceAndPath(MocapMod.MOD_ID, permission);
		return PermissionPredicates.custom((context) -> allowAnyway.getAsBoolean() || context.checkPermission(id, defaultLevel), true);
	}

	@Override public Predicate<CommandSourceStack> requirePermission(String permission, PermissionLevel defaultLevel)
	{
		return PermissionPredicates.require(Identifier.fromNamespaceAndPath(MocapMod.MOD_ID, permission), defaultLevel);
	//?} elif <1.21.11 {
	/*@Override public Predicate<CommandSourceStack> requirePermission(String permission, int defaultLevel)
	{
		return (source) -> source.hasPermission(defaultLevel);
	*///?} elif =1.21.11 {
	/*@Override public Predicate<CommandSourceStack> requirePermission(String permission, PermissionLevel defaultLevel)
	{
		return (source) -> source.permissions().hasPermission(new Permission.HasCommandLevel(defaultLevel));
	*///?} elif >=26.1 && <26.4 {
	/*@Override public Predicate<CommandSourceStack> requirePermission(String permission, PermissionLevel defaultLevel)
	{
		return PermissionPredicates.require(Identifier.fromNamespaceAndPath(MocapMod.MOD_ID, permission), defaultLevel);
	*///?}
	}
}
