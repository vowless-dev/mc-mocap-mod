package net.mt1006.mocap.mocap.playing.playback;

import net.mt1006.mocap.mocap.playing.HiddenEntities;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
//? if >=1.21.3 {
import net.minecraft.world.entity.PositionMoveRotation;
//?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.api.v1.controller.config.MocapPlaybackConfig;
import net.mt1006.mocap.api.v1.extension.MocapPositionTransformer;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.modifiers.MocapEntityFilter;
import net.mt1006.mocap.api.v1.modifiers.MocapModifiers;
import net.mt1006.mocap.events.PlayerConnectionEvent;
import net.mt1006.mocap.mocap.playing.PlaybackManager;
import net.mt1006.mocap.mocap.settings.Settings;
import net.mt1006.mocap.network.MocapPacketS2C;
import net.mt1006.mocap.utils.FakePlayer;
import net.mt1006.mocap.utils.Utils;
import net.mt1006.mocap.voice.VoicePlayer;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;

public class ActionContext implements MocapActionContext
{
	private final MocapRecordingData recordingData;
	private final ServerPlayer owner;
	private final PlayerList packetTargets;
	private final EntityData mainEntityData;
	private final Map<Integer, EntityData> entityDataMap = new HashMap<>();
	private final ServerLevel level;
	private final MocapPlaybackConfig config;
	private final MocapModifiers modifiers;
	private final @Nullable FakePlayer ghostPlayer;
	private final PositionTransformer transformer;
	private final Knockback knockback;
	private final Map<String, Entity> sharedEntities; // common for all recordings in a scene
	private final Map<Integer, Entity> usedSharedEntities = new HashMap<>();
	private boolean mainEntityRemoved = false;
	private @Nullable EntityData currentEntityData = null;
	private Entity entity;
	private Vec3 position;
	private int repeatCounter = 0;
	private static final int SETTLE_TICKS = 2;
	private final Map<Entity, Integer> recentlyMoved = new HashMap<>();
	public boolean skipNextHit = false;
	public final VoicePlayer voicePlayer = new VoicePlayer();

	public ActionContext(MocapRecordingData recordingData, ServerPlayer owner, PlayerList packetTargets, Entity entity,
						 MocapPlaybackConfig config, MocapModifiers modifiers, @Nullable FakePlayer ghostPlayer, PositionTransformer transformer,
						 Map<String, Entity> sharedEntities)
	{
		if (!(entity.level() instanceof ServerLevel))
		{
			throw new RuntimeException("Failed to get ServerLevel for ActionContext!");
		}

		this.recordingData = recordingData;
		this.owner = owner;
		this.packetTargets = packetTargets;
		this.mainEntityData = new EntityData(entity, recordingData.getStartPos());
		this.level = (ServerLevel) entity.level();
		this.config = config;
		this.modifiers = modifiers;
		this.ghostPlayer = ghostPlayer;
		this.transformer = transformer;
		this.knockback = Knockback.register(entity);
		this.sharedEntities = sharedEntities;

		setMainContextEntity();
	}

	@Override public MocapRecordingData getRecordingData()
	{
		return recordingData;
	}

	@Override public Entity getEntity()
	{
		return entity;
	}

	@Override public ServerLevel getLevel()
	{
		return level;
	}

	@Override public MocapPlaybackConfig getConfig()
	{
		return config;
	}

	@Override public MocapModifiers getModifiers()
	{
		return modifiers;
	}

	@Override public MocapPositionTransformer getTransformer()
	{
		return transformer;
	}

	@Override public Entity getMainEntity()
	{
		return mainEntityData.entity;
	}

	@Override public @Nullable ServerPlayer getDummyPlayer()
	{
		return ghostPlayer;
	}

	@Override public @Nullable ServerPlayer getRealOrDummyPlayer()
	{
		return (entity instanceof ServerPlayer) ? (ServerPlayer)entity : ghostPlayer;
	}

	@Override public @Nullable LivingEntity getLivingEntityOrDummyPlayer()
	{
		return (entity instanceof LivingEntity) ? (LivingEntity)entity : ghostPlayer;
	}

	@Override public void setMainContextEntity()
	{
		setContextEntity(mainEntityData);
	}

	@Override public boolean setContextEntity(int id)
	{
		EntityData data = entityDataMap.get(id);
		if (data == null) { return false; }

		setContextEntity(data);
		return true;
	}

	private void setContextEntity(EntityData data)
	{
		if (currentEntityData != null) { currentEntityData.lastPosition = position; }
		currentEntityData = data;

		entity = data.entity;
		position = data.lastPosition;
	}

	@Override public void broadcast(Packet<?> packet)
	{
		packetTargets.broadcastAll(packet);
	}

	@Override public void fluentMovement(Supplier<Packet<?>> packetSupplier)
	{
		fluentMovement(entity, packetSupplier);
	}

	private void fluentMovement(Entity entity, Supplier<Packet<?>> packetSupplier)
	{
		double fluentMovements = Settings.FLUENT_MOVEMENTS.val;
		if (fluentMovements == 0.0) { return; }
		Packet<?> packet = packetSupplier.get();

		if (fluentMovements > 0.0)
		{
			Vec3 pos = entity.position();
			double maxDistSqr = fluentMovements * fluentMovements;

			for (ServerPlayer player : packetTargets.getPlayers())
			{
				if (player.distanceToSqr(pos) > maxDistSqr) { continue; }
				player.connection.send(packet);
			}
		}
		else
		{
			packetTargets.broadcastAll(packet);
		}
	}

	public void enforcePositions()
	{
		if (currentEntityData != null) { currentEntityData.lastPosition = position; }

		for (EntityData data : entityDataMap.values())
		{
						if (data.entity != null && data.entity.isAlive() && data.lastPosition != null)
			{
				Vec3 expectedWorldPos = transformer.transformPos(data.lastPosition);
				// Only snap if they've drifted more than a tiny margin to prevent weird packet micro-jitter
				if (data.entity.position().distanceToSqr(expectedWorldPos) > 0.0001)
				{
					boolean isPassenger = data.entity.isPassenger();
					if (!hasPhysics(data.entity) || isPassenger) {
						data.entity.setPos(expectedWorldPos);
						data.entity.setDeltaMovement(0, 0, 0);
					}
				}
			}
		}
	}

	/** Checks if another recording in the scene already plays the same entity in the same place. */
	public boolean useSharedEntity(int id, String sourceUuid, Vec3 position)
	{
		Entity sharedEntity = sharedEntities.get(getSharedEntityKey(sourceUuid, position));
		if (sharedEntity == null || sharedEntity.isRemoved()) { return false; }

		usedSharedEntities.put(id, sharedEntity);
		return true;
	}

	public void shareEntity(Entity entity, String sourceUuid, Vec3 position)
	{
		sharedEntities.put(getSharedEntityKey(sourceUuid, position), entity);
	}

	public @Nullable Entity getSharedEntity(int id)
	{
		return usedSharedEntities.get(id);
	}

	private String getSharedEntityKey(String sourceUuid, Vec3 position)
	{
		// recordings with different offsets are supposed to have separate entities
		Vec3 offset = transformer.transformPos(position).subtract(position);
		return String.format(Locale.ROOT, "%s/%.2f/%.2f/%.2f", sourceUuid, offset.x + 0.0, offset.y + 0.0, offset.z + 0.0);
	}

	public void tickKnockback()
	{
		Entity actor = mainEntityData.entity;
		if (hasPhysics(actor)) { tickWithoutMovement(actor); }
		movedInThisTick = false;
		boolean moved = hasPhysics(actor)
				? knockback.tickWithPhysics(actor)
				: knockback.tick(actor, transformer.transformPos(position));
		if (!moved) { return; }

		//? if >=1.21.3 {
		fluentMovement(() -> new ClientboundTeleportEntityPacket(actor.getId(),
				PositionMoveRotation.of(actor), Set.of(), actor.onGround()));
		//?} elif <1.21.3 {
		/*fluentMovement(() -> new ClientboundTeleportEntityPacket(actor));
		*///?}
	}

	/**
	 * Minecraft also sends the movement on its own, relatively to the previous position. In some versions clients add it to
	 * the position that they already received, so after the last movement the exact position has to be sent again.
	 */
	public void settlePositions()
	{
		recentlyMoved.entrySet().removeIf((entry) ->
		{
			Entity movedEntity = entry.getKey();
			int ticksLeft = entry.getValue() - 1;
			if (movedEntity.isRemoved() || movedEntity.isPassenger()) { return true; }
			if (ticksLeft < SETTLE_TICKS)
			{
				//? if >=1.21.3 {
				fluentMovement(movedEntity, () -> new ClientboundTeleportEntityPacket(movedEntity.getId(),
						PositionMoveRotation.of(movedEntity), Set.of(), movedEntity.onGround()));
				//?} elif <1.21.3 {
				/*fluentMovement(movedEntity, () -> new ClientboundTeleportEntityPacket(movedEntity));
				*///?}
			}
			entry.setValue(ticksLeft);
			return ticksLeft <= 0;
		});
	}

	public void resetKnockback()
	{
		knockback.reset();
	}

	public void removeAdditionalEntities()
	{
		HiddenEntities.showAll(this);
		entityDataMap.values().forEach((data) -> removeEntity(data.entity, level));
		entityDataMap.clear();
	}

	public void removeMainEntity()
	{
		if (mainEntityRemoved) { return; }
		mainEntityRemoved = true;
		Knockback.unregister(mainEntityData.entity);

		FakePlayer playerToRemove;
		if (entity instanceof Player)
		{
			if (!(entity instanceof FakePlayer))
			{
				Utils.sendMessage(owner, "error.failed_to_remove_fake_player");
				MocapMod.LOGGER.error("Failed to remove fake player!");
				return;
			}
			playerToRemove = (FakePlayer)entity;
		}
		else
		{
			removeEntity(entity, level);
			if (ghostPlayer == null) { return; }
			playerToRemove = ghostPlayer;
		}

		UUID uuid = playerToRemove.getUUID();
		if (PlayerConnectionEvent.nocolPlayers.contains(uuid))
		{
			for (ServerPlayer player : PlayerConnectionEvent.players)
			{
				MocapPacketS2C.sendNocolPlayerRemove(player, uuid);
				PlayerConnectionEvent.removeNocolPlayer(uuid);
			}
		}
		if (playerToRemove != ghostPlayer) { broadcast(new ClientboundPlayerInfoRemovePacket(List.of(uuid))); }
		playerToRemove.remove(Entity.RemovalReason.KILLED);
		//? if >=26.2 {
		playerToRemove.getAdvancements().clearTriggers();
		//?} elif <26.2 {
		/*playerToRemove.getAdvancements().stopListening();
		*///?}
	}

	private static final double MAX_STEP = 4.0; // it's a teleportation above it
	private static final double MAX_CORRECTION = 0.25;
	private static final double MAX_FOLLOWING_DISTANCE = 0.3;
	private static final double JUMP_VELOCITY = 0.42, JUMP_HEIGHT = 1.2, STEP_HEIGHT = 0.6, MIN_JUMP_SPEED = 0.03;
	private static final int MAX_JUMP_TICKS = 25;
	private int jumpTicks = 0;
	private boolean recordedOnGround = true;
	private boolean movedInThisTick = false;

	private static boolean hasPhysics(Entity entity)
	{
		return Settings.PLAYER_PHYSICS.val && entity instanceof FakePlayer && !entity.isSpectator() && !entity.noPhysics;
	}

	private static void setUsingPhysics(Entity entity, boolean val)
	{
		if (entity instanceof FakePlayer fakePlayer) { fakePlayer.usesPhysics = val; }
	}

	/** Actor doesn't need physics if it's on the recorded path and nothing there is different than it was while recording. */
	private boolean canFollowRecording(Vec3 oldPos, Vec3 newPos, boolean onGround)
	{
		movedInThisTick = true;
		recordedOnGround = onGround;
		if (knockback.isFlying()) { return false; }
		if (newPos.distanceToSqr(oldPos) > MAX_STEP * MAX_STEP) { return true; }
		if (entity.position().distanceToSqr(oldPos) > MAX_FOLLOWING_DISTANCE * MAX_FOLLOWING_DISTANCE) { return false; }

		AABB box = entity.getBoundingBox().move(newPos.subtract(entity.position())).deflate(0.01);
		// game reports that a landing player is on ground before it gets there
		boolean needsGround = onGround && newPos.y - oldPos.y > -0.01;
		return level.noCollision(entity, box) && (!needsGround || !level.noCollision(entity, box.move(0.0, -0.1, 0.0)));
	}

	private void tickPhysics(Vec3 finPos, Vec3 recordedVelocity, double intendedDeltaY, boolean onGround)
	{
		setUsingPhysics(entity, true);
		Vec3 delta = finPos.subtract(entity.position());

		// velocity is corrected to get back to the recorded path
		Vec3 correction = delta.subtract(recordedVelocity);
		double length = correction.horizontalDistance();
		double scale = length > MAX_CORRECTION ? MAX_CORRECTION / length : 1.0;
		Vec3 velocity = knockback.isFlying() ? Vec3.ZERO : recordedVelocity.add(correction.x * scale, 0.0, correction.z * scale);

		updateJump(velocity);
		if (jumpTicks > 0)
		{
			entity.setNoGravity(false);
			entity.setDeltaMovement(new Vec3(velocity.x, jumpTicks == 1 ? JUMP_VELOCITY : entity.getDeltaMovement().y, velocity.z));
			return;
		}

		double velocityY;
		if (!onGround)
		{
			// jumping, swimming, flying, etc. - follow recorded velocity
			velocityY = recordedVelocity.y + (Math.abs(correction.y) < 1.0 ? Math.max(-MAX_CORRECTION, Math.min(MAX_CORRECTION, correction.y)) : 0.0);
		}
		else
		{
			velocityY = entity.getDeltaMovement().y;
			if (intendedDeltaY > 0.0 && velocityY < 0.0) { velocityY = 0.0; } // walking up the stairs
		}
		entity.setNoGravity(!onGround);
		entity.setDeltaMovement(new Vec3(velocity.x, velocityY, velocity.z));

		if (delta.y > 0.0 && intendedDeltaY > 0.0 && onGround)
		{
			entity.move(net.minecraft.world.entity.MoverType.SELF, new Vec3(0.0, Math.min(delta.y, intendedDeltaY + 0.35), 0.0));
		}
	}

	/** With "jump_over_obstacles" actors jump over blocks which weren't there while recording. */
	private void updateJump(Vec3 velocity)
	{
		if (jumpTicks > 0)
		{
			jumpTicks++;
			if (jumpTicks > MAX_JUMP_TICKS || (jumpTicks > 2 && entity.onGround())) { jumpTicks = 0; }
		}
		if (jumpTicks == 0 && Settings.JUMP_OVER_OBSTACLES.val && entity.onGround() && isObstacleAhead(velocity)) { jumpTicks = 1; }
	}

	/** Only for obstacles that players can jump on, lower ones don't need a jump. */
	private boolean isObstacleAhead(Vec3 velocity)
	{
		Vec3 direction = new Vec3(velocity.x, 0.0, velocity.z);
		if (direction.lengthSqr() < MIN_JUMP_SPEED * MIN_JUMP_SPEED) { return false; }

		AABB box = entity.getBoundingBox().deflate(0.01), ahead = box.move(direction.normalize().scale(0.4));
		return !level.noCollision(entity, ahead.move(0.0, STEP_HEIGHT, 0.0))
				&& level.noCollision(entity, ahead.move(0.0, JUMP_HEIGHT, 0.0)) && level.noCollision(entity, box.move(0.0, JUMP_HEIGHT, 0.0));
	}

	/** Recording doesn't contain any movement when the player stands still. */
	private void tickWithoutMovement(Entity actor)
	{
		boolean isElytra = actor instanceof LivingEntity livingActor && livingActor.isFallFlying();
		if (movedInThisTick || entity != actor || actor.isPassenger() || isElytra) { return; }

		Vec3 finPos = transformer.transformPos(position);
		if (canFollowRecording(finPos, finPos, recordedOnGround))
		{
			setUsingPhysics(actor, false);
			if (!actor.position().equals(finPos)) { actor.setPos(finPos); }
		}
		else { tickPhysics(finPos, Vec3.ZERO, 0.0, recordedOnGround); }
	}

	@Override public Vec3 getPosition()
	{
		return position;
	}

		@Override public void changePosition(Vec3 newPos, float rotY, float rotX, boolean transformRot)
	{
		recentlyMoved.put(entity, SETTLE_TICKS + 1);
		boolean isLiving = entity instanceof LivingEntity;
		boolean isElytra = isLiving && ((LivingEntity)entity).isFallFlying();
		boolean isPassenger = entity.isPassenger();
		Vec3 oldFinPos = transformer.transformPos(position);
		if (!hasPhysics(entity) || isElytra || isPassenger || canFollowRecording(oldFinPos, transformer.transformPos(newPos), entity.onGround())) {
			setUsingPhysics(entity, false);
			position = newPos;
			Vec3 finPos = transformer.transformPos(position);
			float finRotY = transformRot ? transformer.transformRotation(rotY) : rotY;
			
			Vec3 trueVelocity = finPos.subtract(oldFinPos);
			entity.setDeltaMovement(trueVelocity);

			if (isElytra) {
				Vec3 delta = finPos.subtract(entity.position());
				entity.move(net.minecraft.world.entity.MoverType.SELF, delta);
				entity.setYRot(finRotY);
				entity.setXRot(rotX);
				entity.setYHeadRot(finRotY);
			} else {
				//? if >=1.21.5 {
				entity.snapTo(entity == mainEntityData.entity ? finPos.add(knockback.getOffset()) : finPos, finRotY, rotX);
				//?} elif <1.21.1 {
				/*Vec3 actorPos = entity == mainEntityData.entity ? finPos.add(knockback.getOffset()) : finPos;
				entity.moveTo(actorPos.x, actorPos.y, actorPos.z, finRotY, rotX);
				*///?} elif >=1.21.1 && <1.21.5 {
				/*entity.moveTo(entity == mainEntityData.entity ? finPos.add(knockback.getOffset()) : finPos, finRotY, rotX);
				*///?}
			}

			//? if >=1.21.5 {
			if (ghostPlayer != null && entity == mainEntityData.entity) { ghostPlayer.snapTo(finPos, finRotY, rotX); }
			//?} elif <1.21.1 {
			/*if (ghostPlayer != null && entity == mainEntityData.entity) { ghostPlayer.moveTo(finPos.x, finPos.y, finPos.z, finRotY, rotX); }
			*///?} elif >=1.21.1 && <1.21.5 {
			/*if (ghostPlayer != null && entity == mainEntityData.entity) { ghostPlayer.moveTo(finPos, finRotY, rotX); }
			*///?}
			if (!isPassenger && finPos.distanceToSqr(oldFinPos) > MAX_STEP * MAX_STEP) { HiddenEntities.respawnAfterTeleport(entity); }
		} else {
			double intendedDeltaY = newPos.y - position.y;
			position = newPos;
			Vec3 finPos = transformer.transformPos(position);
			float finRotY = transformRot ? transformer.transformRotation(rotY) : rotY;
			tickPhysics(finPos, finPos.subtract(oldFinPos), intendedDeltaY, entity.onGround());

			entity.setYRot(finRotY);
			entity.setXRot(rotX);
			entity.setYHeadRot(finRotY);

			//? if >=1.21.5 {
			if (ghostPlayer != null && entity == mainEntityData.entity) { ghostPlayer.snapTo(finPos, finRotY, rotX); }
			//?} elif <1.21.1 {
			/*if (ghostPlayer != null && entity == mainEntityData.entity) { ghostPlayer.moveTo(finPos.x, finPos.y, finPos.z, finRotY, rotX); }
			*///?} elif >=1.21.1 && <1.21.5 {
			/*if (ghostPlayer != null && entity == mainEntityData.entity) { ghostPlayer.moveTo(finPos, finRotY, rotX); }
			*///?}
		}
	}

	@Override public MocapEntityFilter getEntityFilter()
	{
		MocapEntityFilter filter = modifiers.getEntityFilter();
		return filter != null ? filter : config.getPlayEntities();
	}

	@Override public void addEntity(int id, Entity entity, Vec3 position)
	{
		entityDataMap.put(id, new EntityData(entity, position));
	}

	@Override public @Nullable EntityData getEntityData(int id)
	{
		return entityDataMap.get(id);
	}

	@Override public boolean hasEntity(int id)
	{
		return entityDataMap.containsKey(id);
	}

	@Override public void incrementRepeatCounter()
	{
		repeatCounter++;
	}

	@Override public boolean shouldStopRepeat(int iter)
	{
		if (repeatCounter == iter)
		{
			repeatCounter = 0;
			return true;
		}
		return false;
	}

	private void removeEntity(Entity entity, ServerLevel level)
	{
		switch (config.getEntitiesAfterPlayback())
		{
			case REMOVE:
				entity.remove(Entity.RemovalReason.KILLED);

			case KILL:
				Utils.resetDamageCooldown(entity); // for sound effect
				if (entity instanceof FakePlayer) { ((FakePlayer)entity).fakeKill(); }
				//? if >=1.21.3 {
				else { entity.kill(level); }
				//?} elif <1.21.3 {
				/*else { entity.kill(); }
				*///?}
				break;

			case LEFT_UNTOUCHED:
				break;

			case RELEASE_AS_NORMAL:
				entity.setNoGravity(false);
				//? if >=26.3 {
				entity.setPermanentlyInvulnerable(false);
				//?} elif <26.3 {
				/*entity.setInvulnerable(false);
				*///?}
				entity.removeTag(PlaybackManager.MOCAP_ENTITY_TAG);
				if (entity instanceof Mob) { ((Mob)entity).setNoAi(false); }
				if (entity instanceof net.minecraft.world.entity.item.ItemEntity item) { item.setDefaultPickUpDelay(); }
				break;

			default:
				throw new IllegalStateException("Unexpected value: " + config.getEntitiesAfterPlayback());
		}
	}
}
