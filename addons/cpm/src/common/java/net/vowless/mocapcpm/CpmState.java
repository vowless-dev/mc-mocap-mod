package net.vowless.mocapcpm;

import com.tom.cpm.common.ServerHandler;
import com.tom.cpm.shared.config.PlayerData;
import com.tom.cpm.shared.network.NetH;
import com.tom.cpm.shared.network.NetHandler;
import com.tom.cpm.shared.network.NetworkUtil;
import com.tom.cpm.shared.network.packet.ReceiveEventS2C;
import com.tom.cpl.nbt.NBTTagCompound;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import org.jetbrains.annotations.Nullable;

import java.util.Base64;

/** Something that the server knows about the model of a player, stored as text. Scale is already recorded by mocap. */
public abstract class CpmState implements MocapStateAction
{
	private final Type type;
	private final String value;

	private CpmState(Type type, String value)
	{
		this.type = type;
		this.value = value;
	}

	public static CpmState read(Type type, Reader reader)
	{
		return type.create(reader.readString());
	}

	public static @Nullable CpmState fromEntity(Type type, Entity entity)
	{
		if (!(entity instanceof ServerPlayer player)) { return null; }
		PlayerData data = getData(player);
		return type.create(data != null ? type.get(data) : "");
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		return !value.equals(((CpmState)previousAction).value);
	}

	@Override public boolean shouldBeInitialized()
	{
		return !value.isEmpty();
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addString(value);
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (!(ctx.getEntity() instanceof ServerPlayer actor)) { return Result.IGNORED; }
		if (getData(actor) == null) { getNet(actor).cpm$setEncodedModelData(new PlayerData()); }

		try { type.set(ServerHandler.netHandler, actor, getData(actor), value); }
		catch (Exception e)
		{
			MocapCpm.LOGGER.warn("Failed to set {} of an actor", type, e);
			return Result.ERROR;
		}
		return Result.OK;
	}

	private static NetH.ServerNetH getNet(ServerPlayer player)
	{
		return ServerHandler.netHandler.getSNetH(player);
	}

	private static @Nullable PlayerData getData(ServerPlayer player)
	{
		return player.connection != null ? getNet(player).cpm$getEncodedModelData() : null;
	}

	private static String encode(byte @Nullable [] data)
	{
		return data != null && data.length > 0 ? Base64.getEncoder().encodeToString(data) : "";
	}

	// mocap recognizes actions by their classes
	private static class Model extends CpmState { Model(String value) { super(Type.MODEL, value); } }
	private static class Gesture extends CpmState { Gesture(String value) { super(Type.GESTURE, value); } }

	public enum Type
	{
		MODEL
		{
			@Override CpmState create(String value) { return new Model(value); }

			@Override String get(PlayerData data) { return encode(data.data); }

			// NetHandler.setSkin isn't used, because it also changes the saved model of the player with the same UUID
			@Override void set(NetHandler<?, ServerPlayer, ?> handler, ServerPlayer actor, PlayerData data, String value)
			{
				data.setModel(value.isEmpty() ? null : value, true, false);
				handler.sendPacketToTracking(actor, NetworkUtil.writeSkinData(handler, data, actor));
			}
		},
		GESTURE
		{
			@Override CpmState create(String value) { return new Gesture(value); }

			@Override String get(PlayerData data) { return encode(data.gestureData); }

			@Override void set(NetHandler<?, ServerPlayer, ?> handler, ServerPlayer actor, PlayerData data, String value)
			{
				data.gestureData = Base64.getDecoder().decode(value);
				NBTTagCompound event = new NBTTagCompound();
				event.setByteArray(NetworkUtil.GESTURE, data.gestureData);
				handler.sendPacketToTracking(actor, new ReceiveEventS2C(actor.getId(), event));
			}
		};

		abstract CpmState create(String value);
		abstract String get(PlayerData data);
		abstract void set(NetHandler<?, ServerPlayer, ?> handler, ServerPlayer actor, PlayerData data, String value);
	}
}
