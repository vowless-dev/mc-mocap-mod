package net.mt1006.mocap.utils;

import com.mojang.authlib.GameProfile;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.*;
import net.minecraft.server.MinecraftServer;
//? if >=1.20.2 {
import net.minecraft.server.level.ClientInformation;
//?}
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
//? if >=1.20.2 {
import net.minecraft.server.network.CommonListenerCookie;
//?}
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.stats.Stat;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
//? if >=1.21.4 {
import net.minecraft.world.level.portal.TeleportTransition;
//?} elif <1.21.1 {
/*import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.RelativeMovement;
import net.mt1006.mocap.mixin.fields.ServerPlayerFields;
*///?} elif =1.21.1 {
/*import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.level.portal.DimensionTransition;
import net.mt1006.mocap.mixin.fields.ServerPlayerFields;
*///?} elif =1.21.3 {
/*import net.minecraft.world.level.portal.TeleportTransition;
import net.mt1006.mocap.mixin.fields.ServerPlayerFields;
*///?}
import net.mt1006.mocap.mocap.playing.playback.RecordingPlayback;
import net.mt1006.mocap.mocap.settings.Settings;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
//? if >=1.20.2 && <1.21.3 {
/*
import java.util.Set;
*///?}

//? if <1.20.2 {
/*import java.util.Set;

*///?}
// FakePlayer class from Forge
public class FakePlayer extends ServerPlayer
{
	//? if >=1.20.2 {
	private static final ClientInformation DEFAULT_CLIENT_INFO = ClientInformation.createDefault();
	//?}
	public RecordingPlayback playback;
	public net.mt1006.mocap.mocap.playing.PlaybackDataManager dataManager = null;
	public String originalName = null;
	public boolean usesPhysics = false; // otherwise it only follows the recording
	private final boolean isInvulnerable;
	private int dyingTicks = -1;
	private boolean killedByPlayback = false;

	public FakePlayer(ServerLevel level, GameProfile profile, boolean isInvulnerable)
	{
		//? if >=1.20.2 {
		super(level.getServer(), level, profile, DEFAULT_CLIENT_INFO);
		this.connection = new FakePlayerNetHandler(level.getServer(), this, profile);
		//?} elif <1.20.2 {
		/*super(level.getServer(), level, profile);
		this.connection = new FakePlayerNetHandler(level.getServer(), this);
		*///?}
		this.isInvulnerable = isInvulnerable;

		//? if >=26.3 {
		this.damageCooldownTime = 0;
		//?} elif <1.20.6 {
		/*((ServerPlayerFields)this).setSpawnInvulnerableTime(0);
		setMaxUpStep(0.6f); // on the server it's 1 for players, so they would slide over blocks
		*///?} elif >=1.20.6 && <1.21.4 {
		/*((ServerPlayerFields)this).setSpawnInvulnerableTime(0);
		*///?} elif >=1.21.4 && <26.3 {
		/*this.invulnerableTime = 0;
		*///?}
	}

	@Override public void tick()
	{
		//? if >=26.3 {
		if (damageCooldownTime > 0) { damageCooldownTime--; }
		//?} elif <26.3 {
		/*if (invulnerableTime > 0) { invulnerableTime--; }
		*///?}

		if (dyingTicks >= 0)
		{
			dyingTicks--;
			if (dyingTicks == 0) { playback.stop(); }
		}

		// for attacking other entities when swinging
		attackStrengthTicker++;

		if (Settings.PLAYER_PHYSICS.val && usesPhysics && !this.isFallFlying() && !this.isPassenger()) {
			if (!this.isNoGravity()) {
				if (this.isInWater() || this.isInLava()) {
					this.setDeltaMovement(this.getDeltaMovement().add(0, -0.02, 0));
				} else {
					this.setDeltaMovement(this.getDeltaMovement().add(0, -0.08, 0));
				}
			}
			this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());

			if (this.isInWater() || this.isInLava()) {
				this.setDeltaMovement(this.getDeltaMovement().multiply(0.0, 0.8, 0.0));
			} else {
				// horizontal movement comes from the recording, without it actor would slide
				this.setDeltaMovement(this.getDeltaMovement().multiply(0.0, 0.98, 0.0));
			}
		}
	}

	//? if >=1.21.3 {
	@Override public ServerPlayer teleport(@NotNull TeleportTransition dimensionTransition) { return null; }
	@Override public void sendSystemMessage(@NotNull Component chatComponent, boolean overlay) { }
	//?} elif <1.21.1 {
	/*@Override public Entity changeDimension(@NotNull ServerLevel level) { return null; }
	@Override public void displayClientMessage(@NotNull Component chatComponent, boolean actionBar) { }
	*///?} elif =1.21.1 {
	/*@Override public Entity changeDimension(@NotNull DimensionTransition dimensionTransition) { return null; }
	@Override public void displayClientMessage(@NotNull Component chatComponent, boolean actionBar) { }
	*///?}
	@Override public void awardStat(@NotNull Stat stat, int amount) { }

	//? if >=1.21.3 {
	@Override public boolean hurtServer(ServerLevel level, DamageSource damageSource, float amount)
	//?} elif <1.21.3 {
	/*@Override public boolean hurt(DamageSource damageSource, float amount)
	*///?}
	{
		if (isInvulnerable && Settings.HURT_BY_PLAYERS.val && damageSource.getEntity() instanceof ServerPlayer attacker && !(attacker instanceof FakePlayer))
		{
			//? if >=26.3 {
			setPermanentlyInvulnerable(false);
			try { return super.hurtServer(level, damageSource, amount); }
			finally { setPermanentlyInvulnerable(true); }
			//?} elif <1.21.3 {
			/*setInvulnerable(false);
			try { return super.hurt(damageSource, amount); }
			finally { setInvulnerable(true); }
			*///?} elif >=1.21.3 && <26.3 {
			/*setInvulnerable(false);
			try { return super.hurtServer(level, damageSource, amount); }
			finally { setInvulnerable(true); }
			*///?}
		}
		//? if >=1.21.3 {
		return (damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || !isInvulnerable) && super.hurtServer(level, damageSource, amount);
		//?} elif <1.21.3 {
		/*return (damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || !isInvulnerable) && super.hurt(damageSource, amount);
		*///?}
	}

	@Override public void die(@NotNull DamageSource source)
	{
		if (killedByPlayback || isDying()) { return; }
		dyingTicks = 20;
		if (Settings.DROP_ITEMS_ON_DEATH.val) { dropItems(); }
	}

	/** Returns true if it was killed during playback, but its death wasn't recorded. */
	public boolean isDying()
	{
		return dyingTicks >= 0;
	}

	private void dropItems()
	{
		for (EquipmentSlot slot : EquipmentSlot.values())
		{
			ItemStack itemStack = getItemBySlot(slot);
			if (itemStack.isEmpty()) { continue; }

			//? if >=1.21.8 {
			spawnAtLocation(level(), itemStack.copy());
			//?} elif <1.21.3 {
			/*spawnAtLocation(itemStack.copy());
			*///?} elif >=1.21.3 && <1.21.8 {
			/*spawnAtLocation(serverLevel(), itemStack.copy());
			*///?}
			setItemSlot(slot, ItemStack.EMPTY);
		}
	//? if >=1.21.4 && <1.21.8 {
	/*}

	@Override public boolean hasClientLoaded()
	{
		// it's necessary for damage playback to work with invulnerability enabled
		// also when killed by playback it's required for animation to be shown
		return true;
	*///?}
	}
	//? if (>=1.21.4 && <1.21.8) || >=1.21.11 {
	
	//?} elif <1.21.3 {
/*
	*///?} elif =1.21.3 {
/*
	
	*///?} elif >=1.21.8 && <1.21.11 {
/*
	@Override public boolean hasClientLoaded()
	{
		// it's necessary for damage playback to work with invulnerability enabled
		// also when killed by playback it's required for animation to be shown
		return true;
	}
	
	*///?}
	public void fakeKill()
	{
		killedByPlayback = true;
		//? if >=1.21.8 {
		kill(level());
		//?} elif <1.21.3 {
		/*kill();
		*///?} elif >=1.21.3 && <1.21.8 {
		/*kill(level() instanceof ServerLevel serverLevel ? serverLevel : null);
		*///?}
	}

	public void fakeRespawn()
	{
		unsetRemoved();
		killedByPlayback = false;
	}

	private static class FakePlayerNetHandler extends ServerGamePacketListenerImpl
	{
		//? if <1.20.2 || >=1.20.6 {
		private static final net.minecraft.network.Connection DUMMY_CONNECTION = new DummyConnection(PacketFlow.CLIENTBOUND);
		//?} elif >=1.20.2 && <1.20.6 {
		/*private static final net.minecraft.network.Connection DUMMY_CONNECTION = new DummyConnection(PacketFlow.SERVERBOUND);
		*///?}

		//? if >=1.20.2 {
		public FakePlayerNetHandler(MinecraftServer server, ServerPlayer player, GameProfile profile)
		//?} elif <1.20.2 {
		/*public FakePlayerNetHandler(MinecraftServer server, ServerPlayer player)
		*///?}
		{
			//? if >=1.21.11 {
			//super(server, DUMMY_CONNECTION, player, new CommonListenerCookie(profile, 0, DEFAULT_CLIENT_INFO));
			super(server, DUMMY_CONNECTION, player, CommonListenerCookie.createInitial(profile, false));
		}

		@Override public boolean hasClientLoaded()
		{
			// it's necessary for damage playback to work with invulnerability enabled
			// also when killed by playback it's required for animation to be shown
			return true;
		}

			//?} elif <1.20.2 {
			/*super(server, DUMMY_CONNECTION, player);
		}

			*///?} elif >=1.20.2 && <1.20.6 {
			/*//super(server, DUMMY_CONNECTION, player, new CommonListenerCookie(profile, 0, DEFAULT_CLIENT_INFO));
			super(server, DUMMY_CONNECTION, player, CommonListenerCookie.createInitial(profile));
		}

			*///?} elif >=1.20.6 && <1.21.11 {
			/*//super(server, DUMMY_CONNECTION, player, new CommonListenerCookie(profile, 0, DEFAULT_CLIENT_INFO));
			super(server, DUMMY_CONNECTION, player, CommonListenerCookie.createInitial(profile, false));
		}

			*///?}
		@Override public void tick() { }
		@Override public void resetPosition() { }
		@Override public void disconnect(Component message) { }
		@Override public void handlePlayerInput(ServerboundPlayerInputPacket packet) { }
		@Override public void handleMoveVehicle(ServerboundMoveVehiclePacket packet) { }
		@Override public void handleAcceptTeleportPacket(ServerboundAcceptTeleportationPacket packet) { }
		@Override public void handleRecipeBookSeenRecipePacket(ServerboundRecipeBookSeenRecipePacket packet) { }
		@Override public void handleRecipeBookChangeSettingsPacket(ServerboundRecipeBookChangeSettingsPacket packet) { }
		@Override public void handleSeenAdvancements(ServerboundSeenAdvancementsPacket packet) { }
		@Override public void handleCustomCommandSuggestions(ServerboundCommandSuggestionPacket packet) { }
		@Override public void handleSetCommandBlock(ServerboundSetCommandBlockPacket packet) { }
		@Override public void handleSetCommandMinecart(ServerboundSetCommandMinecartPacket packet) { }
		//? if <1.21.3 {
		/*@Override public void handlePickItem(ServerboundPickItemPacket packet) { }
		*///?}
		@Override public void handleRenameItem(ServerboundRenameItemPacket packet) { }
		@Override public void handleSetBeaconPacket(ServerboundSetBeaconPacket packet) { }
		@Override public void handleSetStructureBlock(ServerboundSetStructureBlockPacket packet) { }
		@Override public void handleSetJigsawBlock(ServerboundSetJigsawBlockPacket packet) { }
		@Override public void handleJigsawGenerate(ServerboundJigsawGeneratePacket packet) { }
		@Override public void handleSelectTrade(ServerboundSelectTradePacket packet) { }
		@Override public void handleEditBook(ServerboundEditBookPacket packet) { }
		//? if >=1.20.6 {
		@Override public void handleEntityTagQuery(ServerboundEntityTagQueryPacket packet) { }
		@Override public void handleBlockEntityTagQuery(ServerboundBlockEntityTagQueryPacket packet) { }
		//?} elif <1.20.6 {
		/*@Override public void handleEntityTagQuery(ServerboundEntityTagQuery packet) { }
		@Override public void handleBlockEntityTagQuery(ServerboundBlockEntityTagQuery packet) { }
		*///?}
		@Override public void handleMovePlayer(ServerboundMovePlayerPacket packet) { }
		@Override public void teleport(double x, double y, double z, float yaw, float pitch) { }
		@Override public void handlePlayerAction(ServerboundPlayerActionPacket packet) { }
		@Override public void handleUseItemOn(ServerboundUseItemOnPacket packet) { }
		@Override public void handleUseItem(ServerboundUseItemPacket packet) { }
		@Override public void handleTeleportToEntityPacket(ServerboundTeleportToEntityPacket packet) { }
		@Override public void handlePaddleBoat(ServerboundPaddleBoatPacket packet) { }
		@Override public void send(Packet<?> packet) { }
		//? if >=1.21.8 {
		@Override public void send(Packet<?> packet, @Nullable ChannelFutureListener sendListener) { }
		//?} elif <1.21.8 {
		/*@Override public void send(Packet<?> packet, @Nullable net.minecraft.network.PacketSendListener sendListener) { }
		*///?}
		@Override public void handleSetCarriedItem(ServerboundSetCarriedItemPacket packet) { }
		@Override public void handleChat(ServerboundChatPacket packet) { }
		//? if >=26.3 {
		@Override public void handlePunch(ServerboundPunchPacket packet) { }
		//?}
		@Override public void handlePlayerCommand(ServerboundPlayerCommandPacket packet) { }
		@Override public void handleInteract(ServerboundInteractPacket packet) { }
		@Override public void handleClientCommand(ServerboundClientCommandPacket packet) { }
		@Override public void handleContainerClose(ServerboundContainerClosePacket packet) { }
		@Override public void handleContainerClick(ServerboundContainerClickPacket packet) { }
		@Override public void handlePlaceRecipe(ServerboundPlaceRecipePacket packet) { }
		@Override public void handleContainerButtonClick(ServerboundContainerButtonClickPacket packet) { }
		@Override public void handleSetCreativeModeSlot(ServerboundSetCreativeModeSlotPacket packet) { }
		@Override public void handleSignUpdate(ServerboundSignUpdatePacket packet) { }
		@Override public void handlePlayerAbilities(ServerboundPlayerAbilitiesPacket packet) { }
		@Override public void handleChangeDifficulty(ServerboundChangeDifficultyPacket packet) { }
		@Override public void handleLockDifficulty(ServerboundLockDifficultyPacket packet) { }
		//? if <1.21.3 {
		/*@Override public void teleport(double x, double y, double z, float yaw, float pitch, Set<RelativeMovement> relativeSet) { }
		*///?}
		@Override public void ackBlockChangesUpTo(int sequence) { }
		@Override public void handleChatCommand(ServerboundChatCommandPacket packet) { }
		@Override public void handleChatAck(ServerboundChatAckPacket packet) { }
		//? if <1.21.5 {
		/*@Override public void addPendingMessage(PlayerChatMessage message) { }
		*///?}
		@Override public void sendPlayerChatMessage(PlayerChatMessage message, ChatType.Bound boundChatType) { }
		@Override public void sendDisguisedChatMessage(Component content, ChatType.Bound boundChatType) { }
		@Override public void handleChatSessionUpdate(ServerboundChatSessionUpdatePacket packet) { }
	}

	private static class DummyConnection extends net.minecraft.network.Connection
	{
		public DummyConnection(PacketFlow packetFlow)
		{
			super(packetFlow);
			new EmbeddedChannel(this);
		}
	//? if >=1.20.2 && <1.20.6 {
/*
		/^* It would check protocol of the channel, which is never set. ^/
		@Override public void setListener(net.minecraft.network.PacketListener listener) {}
	*///?}
	}
}
