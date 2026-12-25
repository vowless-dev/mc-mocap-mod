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
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.player.Player;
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
					boolean isLiving = data.entity instanceof LivingEntity;
					boolean isPassenger = data.entity.isPassenger();
					if (!Settings.PLAYER_PHYSICS.val || !isLiving || isPassenger) {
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
		boolean moved = Settings.PLAYER_PHYSICS.val
				? knockback.tickWithPhysics(actor)
				: knockback.tick(actor, transformer.transformPos(position));
		if (!moved) { return; }

		fluentMovement(() -> new ClientboundTeleportEntityPacket(actor.getId(),
				PositionMoveRotation.of(actor), Set.of(), actor.onGround()));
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
		playerToRemove.getAdvancements().clearTriggers();
	}

	@Override public Vec3 getPosition()
	{
		return position;
	}

		@Override public void changePosition(Vec3 newPos, float rotY, float rotX, boolean transformRot)
	{
		boolean isLiving = entity instanceof LivingEntity;
		boolean isElytra = isLiving && ((LivingEntity)entity).isFallFlying();
		boolean isPassenger = entity.isPassenger();
		if (!Settings.PLAYER_PHYSICS.val || !isLiving || isElytra || isPassenger) {
			Vec3 oldFinPos = transformer.transformPos(position);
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
				entity.snapTo(entity == mainEntityData.entity ? finPos.add(knockback.getOffset()) : finPos, finRotY, rotX);
			}

			if (ghostPlayer != null && entity == mainEntityData.entity) { ghostPlayer.snapTo(finPos, finRotY, rotX); }
		} else {
			Vec3 oldFinPos = transformer.transformPos(position);
			double intendedDeltaY = newPos.y - position.y;
			position = newPos;
			Vec3 finPos = transformer.transformPos(position);
			float finRotY = transformRot ? transformer.transformRotation(rotY) : rotY;

						Vec3 delta = finPos.subtract(entity.position());
			Vec3 trueVelocity = finPos.subtract(oldFinPos);
			boolean recordedOnGround = entity.onGround();

			double newDy;
			if (!recordedOnGround) {
				// Airborne (jumping/falling/swimming in recording) -> Strictly follow recorded velocity!
				newDy = trueVelocity.y;
				entity.setNoGravity(true);
			} else {
				// On ground in recording -> Let physics handle missing floors
				newDy = entity.getDeltaMovement().y;
				// Prevent gravity buildup when actively stepping up blocks
				if (intendedDeltaY > 0 && newDy < 0) {
					newDy = 0;
				}
				entity.setNoGravity(false);
			}

			// Always enforce recorded horizontal velocity (to simulate movement)
			entity.setDeltaMovement(new Vec3(trueVelocity.x, newDy, trueVelocity.z));
			
			// We only physically move the player via move() if they need a gentle upward nudge 
			// (like walking upstairs or slabs). Downward plunging is handled purely by the deltaMovement above.
			if (delta.y > 0 && intendedDeltaY > 0 && recordedOnGround) {
				delta = new Vec3(0, Math.min(delta.y, intendedDeltaY + 0.35), 0);
				entity.move(net.minecraft.world.entity.MoverType.SELF, delta);
			}

			entity.setYRot(finRotY);
			entity.setXRot(rotX);
			entity.setYHeadRot(finRotY);

			if (ghostPlayer != null && entity == mainEntityData.entity) { ghostPlayer.snapTo(finPos, finRotY, rotX); }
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
				else { entity.kill(level); }
				break;

			case LEFT_UNTOUCHED:
				break;

			case RELEASE_AS_NORMAL:
				entity.setNoGravity(false);
				entity.setPermanentlyInvulnerable(false);
				entity.removeTag(PlaybackManager.MOCAP_ENTITY_TAG);
				if (entity instanceof Mob) { ((Mob)entity).setNoAi(false); }
				break;

			default:
				throw new IllegalStateException("Unexpected value: " + config.getEntitiesAfterPlayback());
		}
	}
}
