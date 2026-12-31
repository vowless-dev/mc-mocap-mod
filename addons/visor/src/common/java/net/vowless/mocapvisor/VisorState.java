package net.vowless.mocapvisor;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import org.jetbrains.annotations.Nullable;
import org.vmstudio.visor.api.common.network.buffer.PoseDataBuffer;
import org.vmstudio.visor.api.server.player.VisorServerPlayer;
import org.vmstudio.visor.core.server.VisorServerImpl;
import org.vmstudio.visor.core.server.network.ServerNetworking;
import org.vmstudio.visor.core.server.player.VRServerPlayerImpl;

import java.util.Arrays;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The VR pose the server knows of a Visor player: head, hands and trackers, plus body type, hand and scale.
 * Actors get it as if their headset sent it, so players with Visor see them move like in VR.
 */
public class VisorState implements MocapStateAction
{
	private static final byte[] NONE = new byte[0];
	private static final Set<UUID> ACTORS = ConcurrentHashMap.newKeySet(); // actors this addon made VR players

	private final boolean vr;
	private final String bodyType;
	private final boolean leftHanded;
	private final float worldScale, fullHeight, gunAngle, rotationY;
	private final byte[] pose; // PoseDataBuffer as Visor writes it

	private VisorState(boolean vr, String bodyType, boolean leftHanded, float worldScale, float fullHeight, float gunAngle, float rotationY, byte[] pose)
	{
		this.vr = vr;
		this.bodyType = bodyType;
		this.leftHanded = leftHanded;
		this.worldScale = worldScale;
		this.fullHeight = fullHeight;
		this.gunAngle = gunAngle;
		this.rotationY = rotationY;
		this.pose = pose;
	}

	private static VisorState off()
	{
		return new VisorState(false, "", false, 1.0f, 0.0f, 0.0f, 0.0f, NONE);
	}

	public static VisorState read(Reader reader, MocapRecordingData data)
	{
		if (!reader.readBoolean()) { return off(); }
		String bodyType = reader.readString();
		boolean leftHanded = reader.readBoolean();
		float worldScale = reader.readFloat(), fullHeight = reader.readFloat(), gunAngle = reader.readFloat(), rotationY = reader.readFloat();
		byte[] pose = new byte[reader.readPackedInt()];
		for (int i = 0; i < pose.length; i++) { pose[i] = reader.readByte(); }
		return new VisorState(true, bodyType, leftHanded, worldScale, fullHeight, gunAngle, rotationY, pose);
	}

	public static @Nullable VisorState fromEntity(Entity entity)
	{
		if (!(entity instanceof ServerPlayer player) || VisorServerImpl.INSTANCE == null) { return null; }
		VisorServerPlayer visorPlayer = VisorServerImpl.INSTANCE.getVisorPlayer(player.getUUID());
		if (!(visorPlayer instanceof VRServerPlayerImpl vrPlayer) || vrPlayer.getPoseDataBuffer() == null) { return off(); }

		FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
		vrPlayer.getPoseDataBuffer().serialize(buffer);
		byte[] pose = new byte[buffer.readableBytes()];
		buffer.readBytes(pose);
		return new VisorState(true, Objects.requireNonNullElse(vrPlayer.getVrBodyType(), "null"), vrPlayer.isLeftHanded(),
				vrPlayer.getWorldScale(), vrPlayer.getFullHeight(), vrPlayer.getGunAngle(), vrPlayer.getRotationY(), pose);
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		VisorState previous = (VisorState)previousAction;
		return vr != previous.vr || leftHanded != previous.leftHanded || worldScale != previous.worldScale || fullHeight != previous.fullHeight
				|| gunAngle != previous.gunAngle || rotationY != previous.rotationY || !bodyType.equals(previous.bodyType) || !Arrays.equals(pose, previous.pose);
	}

	@Override public boolean shouldBeInitialized()
	{
		return vr;
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addBoolean(vr);
		if (!vr) { return; }
		writer.addString(bodyType);
		writer.addBoolean(leftHanded);
		writer.addFloat(worldScale);
		writer.addFloat(fullHeight);
		writer.addFloat(gunAngle);
		writer.addFloat(rotationY);
		writer.addPackedInt(pose.length);
		for (byte b : pose) { writer.addByte(b); }
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (!(ctx.getEntity() instanceof ServerPlayer actor) || VisorServerImpl.INSTANCE == null) { return Result.IGNORED; }
		forgetRemovedActors();

		if (!vr)
		{
			if (ACTORS.remove(actor.getUUID())) { VisorServerImpl.INSTANCE.removePlayer(actor); }
			return Result.OK;
		}

		VRServerPlayerImpl vrPlayer;
		if (VisorServerImpl.INSTANCE.getVisorPlayer(actor.getUUID()) instanceof VRServerPlayerImpl existing) { vrPlayer = existing; }
		else
		{
			vrPlayer = new VRServerPlayerImpl(actor);
			VisorServerImpl.INSTANCE.addVisorPlayer(vrPlayer);
		}
		ACTORS.add(actor.getUUID());

		vrPlayer.setVrBodyType(bodyType);
		vrPlayer.setLeftHanded(leftHanded);
		vrPlayer.setWorldScale(worldScale);
		vrPlayer.setFullHeight(fullHeight);
		vrPlayer.setGunAngle(gunAngle);
		vrPlayer.updateRotationY(rotationY);
		vrPlayer.receivedPosePacket(PoseDataBuffer.deserialize(new FriendlyByteBuf(Unpooled.wrappedBuffer(pose))));
		ServerNetworking.sendVRStatePacketOf(actor); // players send it when their connection ticks, actors have none
		return Result.OK;
	}

	/** Visor forgets players when they leave the server, actors only stop existing, so they're forgotten here. */
	private static void forgetRemovedActors()
	{
		ACTORS.removeIf((uuid) ->
		{
			VisorServerPlayer visorPlayer = VisorServerImpl.INSTANCE.getVisorPlayer(uuid);
			if (visorPlayer != null && !visorPlayer.getMcPlayer().isRemoved()) { return false; }
			if (visorPlayer != null) { VisorServerImpl.INSTANCE.removePlayer(visorPlayer.getMcPlayer()); }
			return true;
		});
	}
}
