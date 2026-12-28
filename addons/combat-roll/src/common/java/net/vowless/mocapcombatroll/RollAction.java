package net.vowless.mocapcombatroll;

import io.netty.buffer.Unpooled;
//? if >=1.21.1 {
import net.combat_roll.network.Packets;
import net.combat_roll.network.ServerNetwork;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
//?} elif <1.20.4 {
/*import net.combatroll.network.ServerNetwork;
import net.minecraft.network.FriendlyByteBuf;
*///?} elif =1.20.4 {
/*import net.combatroll.network.Packets;
import net.combatroll.network.ServerNetwork;
import net.minecraft.network.FriendlyByteBuf;
*///?}
import net.minecraft.server.level.ServerPlayer;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
//? if <1.20.4 {
/*import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
*///?}

/** Stores the whole animation packet, so it doesn't depend on what exactly Combat Roll puts in it. */
public class RollAction implements MocapAction
{
	//? if <1.20.4 {
	/*private static final String RECEIVER = "lambda$initializeHandlers$5";
	private static @Nullable Method receiver = null;
	*///?}
	private final byte[] data;

	//? if >=1.21.1 {
	public RollAction(Packets.RollPublish packet, RegistryAccess registryAccess)
	//?} elif <1.20.4 {
	/*public RollAction(byte[] data)
	*///?} elif =1.20.4 {
	/*public RollAction(Packets.RollPublish packet)
	*///?}
	{
		//? if >=1.21.1 {
		RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), registryAccess);
		packet.write(buffer);
		data = new byte[buffer.readableBytes()];
		buffer.readBytes(data);
		//?} elif <1.20.4 {
		/*this.data = data;
		*///?} elif =1.20.4 {
		/*FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
		packet.write(buffer);
		data = new byte[buffer.readableBytes()];
		buffer.readBytes(data);
		*///?}
	}

	public RollAction(Reader reader)
	{
		data = new byte[reader.readPackedInt()];
		for (int i = 0; i < data.length; i++) { data[i] = reader.readByte(); }
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addPackedInt(data.length);
		for (byte b : data) { writer.addByte(b); }
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (!(ctx.getEntity() instanceof ServerPlayer actor)) { return Result.IGNORED; }

		//? if >=1.21.1 {
		// ID of the player is replaced with ID of the actor by Combat Roll
		Packets.RollPublish packet = Packets.RollPublish.read(
				new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(data), ctx.getLevel().registryAccess()));
		ServerNetwork.handleRollPublish(packet, ctx.getLevel().getServer(), actor);
		return Result.OK;
		//?} elif <1.20.4 {
		/*try
		{
			// ID of the player is replaced with ID of the actor by it
			if (receiver == null) { receiver = findReceiver(); }
			receiver.invoke(null, ctx.getLevel().getServer(), actor, actor.connection, new FriendlyByteBuf(Unpooled.wrappedBuffer(data)), null);
			return Result.OK;
		}
		catch (ReflectiveOperationException e)
		{
			MocapCombatRoll.LOGGER.warn("Failed to play roll", e);
			return Result.ERROR;
		}
	}

	private static Method findReceiver() throws NoSuchMethodException
	{
		for (Method method : ServerNetwork.class.getDeclaredMethods())
		{
			if (!method.getName().equals(RECEIVER)) { continue; }
			method.setAccessible(true);
			return method;
		}
		throw new NoSuchMethodException(RECEIVER);
		*///?} elif =1.20.4 {
		/*// ID of the player is replaced with ID of the actor by Combat Roll
		Packets.RollPublish packet = Packets.RollPublish.read(
				new FriendlyByteBuf(Unpooled.wrappedBuffer(data)));
		ServerNetwork.handleRollPublish(packet, ctx.getLevel().getServer(), actor);
		return Result.OK;
		*///?}
	}
}
