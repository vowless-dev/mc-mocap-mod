package net.vowless.mocapbettercombat;

import io.netty.buffer.Unpooled;
//? if >=1.20.4 {
import net.bettercombat.network.Packets;
//?}
import net.bettercombat.network.ServerNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
//? if <1.20.4 {
/*import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
*///?}

/** Stores the whole animation packet, so it doesn't depend on what exactly Better Combat puts in it. */
public class AttackAnimationAction implements MocapAction
{
	//? if <1.20.4 {
	/*private static final String RECEIVER = "lambda$initializeHandlers$3";
	private static @Nullable Method receiver = null;
	*///?}
	private final byte[] data;

	//? if >=1.20.4 {
	public AttackAnimationAction(Packets.AttackAnimation packet)
	//?} elif <1.20.4 {
	/*public AttackAnimationAction(byte[] data)
	*///?}
	{
		//? if >=1.20.4 {
		FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
		packet.write(buffer);
		data = new byte[buffer.readableBytes()];
		buffer.readBytes(data);
		//?} elif <1.20.4 {
		/*this.data = data;
		*///?}
	}

	public AttackAnimationAction(Reader reader)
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

		//? if >=1.20.4 {
		// ID of the player is replaced with ID of the actor by Better Combat
		Packets.AttackAnimation packet = Packets.AttackAnimation.read(new FriendlyByteBuf(Unpooled.wrappedBuffer(data)));
		ServerNetwork.handleAttackAnimation(packet, ctx.getLevel().getServer(), actor);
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
			MocapBetterCombat.LOGGER.warn("Failed to play attack animation", e);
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
		*///?}
	}
}
