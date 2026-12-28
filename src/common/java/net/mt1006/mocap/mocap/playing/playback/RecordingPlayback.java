package net.mt1006.mocap.mocap.playing.playback;

import com.google.common.collect.Iterables;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
//? if >=1.21.11 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
//?}
import net.minecraft.world.entity.Entity;
//? if >=1.21.11 {
import net.minecraft.world.entity.EquipmentSlot;
//?}
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
//? if >=1.21.11 {
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.KineticWeapon;
//?}
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.api.v1.controller.config.MocapDimensionSource;
import net.mt1006.mocap.api.v1.controller.config.MocapPlaybackConfig;
import net.mt1006.mocap.api.v1.controller.config.MocapPlayerNameHandling;
import net.mt1006.mocap.api.v1.controller.playable.MocapRecordingFile;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocap.api.v1.io.CommandInfo;
import net.mt1006.mocap.api.v1.modifiers.MocapModifiers;
import net.mt1006.mocap.api.v1.modifiers.MocapPlayerSkin;
import net.mt1006.mocap.events.PlayerConnectionEvent;
import net.mt1006.mocap.mocap.actions.Die;
import net.mt1006.mocap.mocap.files.Files;
import net.mt1006.mocap.mocap.files.RecordingData;
import net.mt1006.mocap.mocap.playing.PlaybackDataManager;
import net.mt1006.mocap.mocap.recording.RecordedEntityState;
import net.mt1006.mocap.mocap.settings.Settings;
import net.mt1006.mocap.network.MocapPacketS2C;
//? if >=1.21.11 {
import net.mt1006.mocap.utils.EntityData;
//?}
import net.mt1006.mocap.utils.FakePlayer;
import net.mt1006.mocap.utils.ProfileUtils;
import net.mt1006.mocap.utils.Utils;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.List;

public class RecordingPlayback extends Playback
{
	private final RecordingData recording;
	private final ActionContext ctx;
	//? if >=1.21.11 {
	private static final byte FLAG_USING_ITEM = 0b01, FLAG_USING_OFF_HAND = 0b10;
	//?}
	private int pos = 0;
	private @Nullable RecordedEntityState stateBeforeStart = null;
	//? if >=1.21.11 {
	private int itemUseTicks = 0;
	//?}

	private RecordingPlayback(boolean isRoot, @Nullable ServerPlayer owner, MocapPlaybackConfig config,
							  MocapModifiers modifiers, RecordingData recording, ActionContext ctx)
	{
		super(isRoot, owner, config, modifiers);
		this.recording = recording;
		this.ctx = ctx;
	}

	public static @Nullable RecordingPlayback start(CommandInfo info, boolean isRoot, PlaybackDataManager dataManager,
													RecordingData recording, MocapPlaybackConfig config,
													MocapModifiers modifiers, @Nullable PositionTransformer parentTransformer)
	{
		if (recording == null) { throw new RuntimeException("Provided recording data is null!"); }

		ProfileUtils.Profile oldProfile = getGameProfile(info, config, dataManager.resolveName(info, modifiers.getPlayerName()),
				recording.assignedProfile, modifiers.getPlayerSkin().getSource() == MocapPlayerSkin.Source.DEFAULT);
		String fakePlayerName = modifiers.getHideNametag() || Settings.HIDE_NAMETAGS.val ? "" : oldProfile.name;
		GameProfile newProfile = createNewProfile(info, dataManager, fakePlayerName, oldProfile.skin, modifiers.getPlayerSkin());

		ServerLevel level = getLevel(info, recording, config.getDimensionSource());
		PlayerList packetTargets = info.getServer().getPlayerList();
		Entity entity;
		FakePlayer ghost = null;

		Vec3 center = modifiers.getTransformations().calculateCenter(recording.startPos);
		PositionTransformer transformer = new PositionTransformer(modifiers.getTransformations(), parentTransformer, center);
		boolean delayedStart = (modifiers.getTimeModifiers().getStartDelay().ticks != 0);

		if (!modifiers.getPlayerAsEntity().isEnabled())
		{
			FakePlayer fakePlayer = new FakePlayer(level, newProfile, config.getInvulnerablePlayback());
			fakePlayer.originalName = recording.assignedProfile.name();
			fakePlayer.dataManager = dataManager;
			entity = fakePlayer;

			fakePlayer.gameMode.changeGameModeForPlayer(Settings.USE_CREATIVE_GAME_MODE.val ? GameType.CREATIVE : GameType.SURVIVAL);
			recording.initEntityPosition(fakePlayer, transformer, delayedStart);
			modifiers.getTransformations().applyScaleToPlayer(fakePlayer);

			packetTargets.broadcastAll(new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.ADD_PLAYER, fakePlayer));
			level.addNewPlayer(fakePlayer);

			recording.preExecute(new PreExecuteContext(recording, entity, level, config, modifiers, transformer));
			RecordingData.setSkinParts(fakePlayer);

			if (!config.getCanPushEntities())
			{
				for (ServerPlayer player : PlayerConnectionEvent.players)
				{
					MocapPacketS2C.sendNocolPlayerAdd(player, fakePlayer.getUUID());
					PlayerConnectionEvent.addNocolPlayer(fakePlayer.getUUID());
				}
			}
		}
		else
		{
			entity = modifiers.getPlayerAsEntity().createEntity(level);
			if (entity == null)
			{
				info.sendFailure("playback.start.warning.unknown_entity", modifiers.getPlayerAsEntity().getRawEntityId());
				return null;
			}

			recording.initEntityPosition(entity, transformer, delayedStart);
			entity.setDeltaMovement(0.0, 0.0, 0.0);
			//? if >=26.3 {
			entity.setPermanentlyInvulnerable(config.getInvulnerablePlayback());
			//?} elif <26.3 {
			/*entity.setInvulnerable(config.getInvulnerablePlayback());
			*///?}
			entity.setNoGravity(true);
			if (entity instanceof Mob) { ((Mob)entity).setNoAi(true); }
			modifiers.getTransformations().applyScaleToPlayer(entity);

			level.addFreshEntity(entity);
			recording.preExecute(new PreExecuteContext(recording, entity, level, config, modifiers, transformer));

			if (Settings.ALLOW_GHOSTS.val)
			{
				ghost = new FakePlayer(level, newProfile, config.getInvulnerablePlayback());
				ghost.originalName = recording.assignedProfile.name();
				ghost.dataManager = dataManager;
				ghost.gameMode.changeGameModeForPlayer(Settings.USE_CREATIVE_GAME_MODE.val ? GameType.CREATIVE : GameType.SURVIVAL);
				recording.initEntityPosition(ghost, transformer, delayedStart);
				level.addNewPlayer(ghost);
			}
		}

		ActionContext ctx = new ActionContext(recording, info.getSourcePlayer(), packetTargets, entity, config, modifiers, ghost, transformer, dataManager.sharedEntities);
		RecordingPlayback playback = new RecordingPlayback(isRoot, info.getSourcePlayer(), config, modifiers, recording, ctx);

		applyHealth(entity);
		if (entity instanceof FakePlayer) { ((FakePlayer)entity).playback = playback; }
		else if (ghost != null) { ghost.playback = playback; }

		return playback;
	}

	private static ServerLevel getLevel(CommandInfo info, RecordingData recording, MocapDimensionSource dimensionSource)
	{
		if (recording.dimensionId == null)
		{
			return switch (dimensionSource)
			{
				case ASSIGNED_OR_CURRENT, CURRENT -> info.getLevel();
				case ASSIGNED_OR_OVERWORLD, OVERWORLD -> info.getServer().overworld();
			};
		}
		else
		{
			return switch (dimensionSource)
			{
				case ASSIGNED_OR_CURRENT, ASSIGNED_OR_OVERWORLD -> info.getServer()
						.getLevel(ResourceKey.create(Registries.DIMENSION, recording.dimensionId));
				case CURRENT -> info.getLevel();
				case OVERWORLD -> info.getServer().overworld();
			};
		}
	}

	private static ProfileUtils.Profile getGameProfile(CommandInfo info, MocapPlaybackConfig config, @Nullable String profileName,
													   MocapRecordingFile.AssignedProfile recordedProfile, boolean fetchSkin)
	{
		Entity entity = info.getSourceEntity();
		PlayerList playerList = info.getServer().getPlayerList();

		if (profileName == null)
		{
			boolean startAsRecorded = config.getStartAsRecorded();
			if (startAsRecorded && recordedProfile.name() != null && recordedProfile.skinValue() != null)
			{
				return ProfileUtils.Profile.withSkin(recordedProfile.name(),
						new Property("textures", recordedProfile.skinValue(), recordedProfile.skinSignature()));
			}

			if (startAsRecorded && recordedProfile.name() != null) {
				profileName = recordedProfile.name();
			}
			else
			{
				ServerPlayer sourcePlayer = null;
				if (entity instanceof ServerPlayer) { sourcePlayer = (ServerPlayer)entity; }

				if (sourcePlayer != null) {
					//? if >=1.21.10 {
					profileName = sourcePlayer.getGameProfile().name();
					//?} elif <1.21.10 {
					/*profileName = sourcePlayer.getGameProfile().getName();
					*///?}
					ProfileUtils.Profile fetched = ProfileUtils.getProfile(info.getServer(), MocapPlayerNameHandling.IGNORE_AND_REPLACE_CASING, profileName, true);
					//? if >=1.21.10 {
					Property skinProp = fetched.skin != null ? fetched.skin : Iterables.getFirst(sourcePlayer.getGameProfile().properties().get("textures"), null);
					//?} elif <1.21.10 {
					/*Property skinProp = fetched.skin != null ? fetched.skin : Iterables.getFirst(sourcePlayer.getGameProfile().getProperties().get("textures"), null);
					*///?}
					return fetchSkin ? ProfileUtils.Profile.withSkin(profileName, skinProp) : ProfileUtils.Profile.withoutSkin(profileName);
				}
				//? if >=1.21.10 {
				else if (!playerList.getPlayers().isEmpty()) { profileName = playerList.getPlayers().get(0).getGameProfile().name(); }
				//?} elif <1.21.10 {
				/*else if (!playerList.getPlayers().isEmpty()) { profileName = playerList.getPlayers().get(0).getGameProfile().getName(); }
				*///?}
				else { profileName = "Player"; }
			}
		}

		return (fetchSkin || config.getPlayerNameHandling() == MocapPlayerNameHandling.IGNORE_AND_REPLACE_CASING)
				? ProfileUtils.getProfile(info.getServer(), config.getPlayerNameHandling(), profileName, fetchSkin)
				: ProfileUtils.Profile.withoutSkin(profileName);
	}

	private static GameProfile createNewProfile(CommandInfo info, PlaybackDataManager dataManager, String name,
												@Nullable Property oldSkinProperty, MocapPlayerSkin playerSkin)
	{
		playerSkin = playerSkin.resolveList(dataManager);

		Property skinProperty = playerSkin.getSkinProperty(info, oldSkinProperty);
		Property customSkinProperty = playerSkin.getCustomSkinProperty();

		if (playerSkin.getSource() == MocapPlayerSkin.Source.FROM_FILE && playerSkin.getPath() != null)
		{
			File skinFile = Files.getSkinFile(playerSkin.getPath());
			if (skinFile == null || !skinFile.isFile()) { info.sendFailure("playback.start.warning.skin.file_not_found", playerSkin.getPath()); }
		}
		return ProfileUtils.createGameProfile(name, skinProperty, customSkinProperty);
	}

	@Override public void executeTick()
	{
		int startDelay = modifiers.getTimeModifiers().getStartDelay().ticks;
		int waitOnStart = modifiers.getTimeModifiers().getWaitOnStart().ticks;

		if (startDelay == tickCounter)
		{
			boolean delayedStart = (modifiers.getTimeModifiers().getStartDelay().ticks != 0);
			if (delayedStart) { recording.initEntityPosition(ctx.getEntity(), ctx.getTransformer(), false); }

			recording.firstExecute(ctx.getEntity());
			if (stateBeforeStart == null) { stateBeforeStart = new RecordedEntityState(ctx.getEntity()); }
			else { stateBeforeStart.restore(ctx, ctx.getEntity()); } // otherwise it would still have items from the end of the recording
			tickInitialActions();
		}
		if (startDelay + waitOnStart <= tickCounter)
		{
			// killed actor shouldn't follow its path during death animation
			if (!(ctx.getMainEntity() instanceof FakePlayer fakePlayer && fakePlayer.isDying()))
			{
				//? if >=1.21.11 {
				Vec3 previousPos = ctx.getMainEntity().position();
				//?}
				tickActions();
				ctx.enforcePositions();
				//? if >=1.21.11 {
				tickUsedItem(previousPos);
				//?}
			}
			ctx.tickKnockback();
			ctx.settlePositions();
		}
	}

	private static void applyHealth(Entity entity)
	{
		double health = Settings.ACTOR_HEALTH.val;
		if (health <= 0.0 || !(entity instanceof LivingEntity livingEntity)) { return; }

		AttributeInstance maxHealth = livingEntity.getAttribute(Attributes.MAX_HEALTH);
		if (maxHealth != null) { maxHealth.setBaseValue(health); }
		livingEntity.setHealth(livingEntity.getMaxHealth());
	//? if >=1.21.11 {
	}

	/** Weapons that deal damage while being held (spears), depending on speed of their user. */
	private void tickUsedItem(Vec3 previousPos)
	{
		if (!(ctx.getMainEntity() instanceof FakePlayer player)) { return; }
		player.setKnownMovement(player.position().subtract(previousPos));

		byte flags = EntityData.LIVING_ENTITY_FLAGS.valOrDef(player, (byte)0);
		if ((flags & FLAG_USING_ITEM) == 0)
		{
			itemUseTicks = 0;
			return;
		}

		itemUseTicks++;
		if (config.getHitRange() <= 0.0) { return; }

		boolean offHand = (flags & FLAG_USING_OFF_HAND) != 0;
		ItemStack itemStack = player.getItemInHand(offHand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
		KineticWeapon weapon = itemStack.get(DataComponents.KINETIC_WEAPON);
		if (weapon == null) { return; }

		weapon.damageEntities(itemStack, itemStack.getUseDuration(player) - itemUseTicks, player,
				offHand ? EquipmentSlot.OFFHAND : EquipmentSlot.MAINHAND);
	//?}
	}

	@Override public void preview()
	{
		recording.initEntityPosition(ctx.getEntity(), ctx.getTransformer(), false);
		recording.firstExecute(ctx.getEntity());
		tickInitialActions();
	}

	@Override public void collectActors(List<Entity> actors)
	{
		if (!stopped) { actors.add(ctx.getMainEntity()); }
	}

	private void tickInitialActions()
	{
		int tempPos = 0;
		while (true)
		{
			MocapAction.Result result = recording.executeAction(ctx, config, true, tempPos++);
			switch (result)
			{
				case OK, IGNORED:
					break;

				case NEXT_TICK, REPEAT_TICK, END:
					return;

				case ERROR:
					Utils.sendMessage(owner, "error.playback_error");
					MocapMod.LOGGER.error("Something went wrong during initial tick!");
					finished = true;
					return;

				default:
					throw new IllegalStateException("Unexpected value: " + result);
			}
		}
	}

	private void tickActions()
	{
		while (true)
		{
			MocapAction.Result result = recording.executeAction(ctx, config, false, pos++);
			switch (result)
			{
				case OK, IGNORED:
					break;

				case NEXT_TICK:
					return;

				case REPEAT_TICK:
					pos--;
					return;

				case END:
					if (recording.endsWithDeath) { Die.INSTANCE.execute(ctx); }
					finishOrWaitOnEnd();
					return;

				case ERROR:
					Utils.sendMessage(owner, "error.playback_error");
					MocapMod.LOGGER.error("Something went wrong during playback!");
					finished = true;
					return;

				default:
					throw new IllegalStateException("Unexpected value: " + result);
			}
		}
	}

	@Override public void stop()
	{
		if (!stopped)
		{
			if (finished) { ctx.voicePlayer.finish(ctx.getMainEntity()); }
			else { ctx.voicePlayer.close(); }
			ctx.removeMainEntity();
			ctx.removeAdditionalEntities();
			finished = true;
			stopped = true;
		}
	}

	@Override protected void loop()
	{
		boolean delayedStart = (modifiers.getTimeModifiers().getStartDelay().ticks != 0);
		recording.initEntityPosition(ctx.getEntity(), ctx.getTransformer(), delayedStart);

		ctx.removeAdditionalEntities();
		ctx.resetKnockback();
		pos = 0;
		tickCounter = 0;
		finished = false;
	}

	@Override protected boolean shouldSelfStop()
	{
		return finished && (isRoot || !modifiers.getTimeModifiers().getWaitForParentEnd() || !ctx.getEntity().isAlive());
	}
}
