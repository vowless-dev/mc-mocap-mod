package net.vowless.mocapvivecraft;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerPlayerConnection;
import net.minecraft.world.entity.Entity;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import org.jetbrains.annotations.Nullable;
import org.vivecraft.common.network.VrPlayerState;
import org.vivecraft.common.network.packet.s2c.VRActivePayloadS2C;
import org.vivecraft.server.ServerNetworking;
import org.vivecraft.server.ServerVRPlayers;
import org.vivecraft.server.ServerVivePlayer;

import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The VR pose the server knows of a player: head and hands (and body trackers), as Vivecraft sends it to the other players.
 * Actors get it as if their headset sent it, so players with Vivecraft see them move like in VR.
 */
public class VRState implements MocapStateAction
{
	private static final byte[] NONE = new byte[0];
	private static final Set<UUID> ACTORS = ConcurrentHashMap.newKeySet(); // actors this addon made VR players

	private final boolean vr;
	private final float worldScale, heightScale;
	private final byte[] pose; // VrPlayerState as Vivecraft writes it

	private VRState(boolean vr, float worldScale, float heightScale, byte[] pose)
	{
		this.vr = vr;
		this.worldScale = worldScale;
		this.heightScale = heightScale;
		this.pose = pose;
	}

	public static VRState read(Reader reader, MocapRecordingData data)
	{
		if (!reader.readBoolean()) { return new VRState(false, 1.0f, 1.0f, NONE); }
		float worldScale = reader.readFloat(), heightScale = reader.readFloat();
		byte[] pose = new byte[reader.readPackedInt()];
		for (int i = 0; i < pose.length; i++) { pose[i] = reader.readByte(); }
		return new VRState(true, worldScale, heightScale, pose);
	}

	public static @Nullable VRState fromEntity(Entity entity)
	{
		if (!(entity instanceof ServerPlayer player)) { return null; }
		ServerVivePlayer vivePlayer = ServerVRPlayers.getVivePlayer(player);
		VrPlayerState state = vivePlayer != null && vivePlayer.isVR() ? vivePlayer.vrPlayerState() : null;
		if (state == null) { return new VRState(false, 1.0f, 1.0f, NONE); }

		FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
		state.serialize(buffer);
		byte[] pose = new byte[buffer.readableBytes()];
		buffer.readBytes(pose);
		return new VRState(true, vivePlayer.worldScale, vivePlayer.heightScale, pose);
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		VRState previous = (VRState)previousAction;
		return vr != previous.vr || worldScale != previous.worldScale || heightScale != previous.heightScale || !Arrays.equals(pose, previous.pose);
	}

	@Override public boolean shouldBeInitialized()
	{
		return vr;
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addBoolean(vr);
		if (!vr) { return; }
		writer.addFloat(worldScale);
		writer.addFloat(heightScale);
		writer.addPackedInt(pose.length);
		for (byte b : pose) { writer.addByte(b); }
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (!(ctx.getEntity() instanceof ServerPlayer actor) || actor.level().getServer() == null) { return Result.IGNORED; }
		Map<UUID, ServerVivePlayer> players = ServerVRPlayers.getPlayersWithVivecraft(actor.level().getServer());
		forgetRemovedActors(players);

		if (!vr)
		{
			ServerVivePlayer vivePlayer = players.get(actor.getUUID());
			if (vivePlayer != null && vivePlayer.isVR())
			{
				vivePlayer.setVR(false);
				for (ServerPlayerConnection connection : ServerNetworking.getTrackingPlayers(actor))
				{
					//? if >=26.1 {
					connection.send(org.vivecraft.Xplat.INSTANCE.getS2CPacket(new VRActivePayloadS2C(false, actor.getUUID())));
					//?} else {
					/*connection.send(org.vivecraft.Xplat.getS2CPacket(new VRActivePayloadS2C(false, actor.getUUID())));
					*///?}
				}
			}
			return Result.OK;
		}

		ServerVivePlayer vivePlayer = players.computeIfAbsent(actor.getUUID(), (uuid) -> new ServerVivePlayer(actor));
		ACTORS.add(actor.getUUID());
		FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(pose));
		vivePlayer.setVrPlayerState(VrPlayerState.deserialize(buffer, 0));
		vivePlayer.worldScale = worldScale;
		vivePlayer.heightScale = heightScale;
		vivePlayer.setVR(true);
		ServerNetworking.sendVrPlayerStateToClients(vivePlayer);
		return Result.OK;
	}

	/** Vivecraft forgets players when they leave the server, actors only stop existing, so they're forgotten here. */
	private static void forgetRemovedActors(Map<UUID, ServerVivePlayer> players)
	{
		ACTORS.removeIf((uuid) ->
		{
			ServerVivePlayer vivePlayer = players.get(uuid);
			if (vivePlayer != null && !vivePlayer.player.isRemoved()) { return false; }
			players.remove(uuid);
			return true;
		});
	}
}
