package net.vowless.mocapfigura.network;

//? if >=1.20.6 {
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?} elif <1.20.2 {
/*import net.minecraft.network.FriendlyByteBuf;
*///?} elif >=1.20.2 && <1.20.6 {
/*import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
*///?}
import net.minecraft.resources.ResourceLocation;
import net.vowless.mocapfigura.MocapFigura;

import java.util.UUID;

/** Server to client: recorded ping for the avatar of an actor. */
//? if >=1.20.6 {
public record ActorPingPayload(UUID actor, int id, byte[] data) implements CustomPacketPayload
//?} elif <1.20.2 {
/*public record ActorPingPayload(UUID actor, int pingId, byte[] data) implements Payload
*///?} elif >=1.20.2 && <1.20.6 {
/*public record ActorPingPayload(UUID actor, int pingId, byte[] data) implements CustomPacketPayload
*///?}
{
	//? if >=1.21.1 {
	public static final Type<ActorPingPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MocapFigura.MOD_ID, "actor_ping"));
	public static final StreamCodec<ByteBuf, ActorPingPayload> CODEC = StreamCodec.composite(
			UUIDUtil.STREAM_CODEC, ActorPingPayload::actor,
			ByteBufCodecs.INT, ActorPingPayload::id,
			ByteBufCodecs.byteArray(PingPayload.MAX_LENGTH), ActorPingPayload::data,
			ActorPingPayload::new);
	//?} elif <1.20.6 {
	/*public static final ResourceLocation ID = new ResourceLocation(MocapFigura.MOD_ID, "actor_ping");
	*///?} elif =1.20.6 {
	/*public static final Type<ActorPingPayload> TYPE = new Type<>(new ResourceLocation(MocapFigura.MOD_ID, "actor_ping"));
	public static final StreamCodec<ByteBuf, ActorPingPayload> CODEC = StreamCodec.composite(
			UUIDUtil.STREAM_CODEC, ActorPingPayload::actor,
			ByteBufCodecs.INT, ActorPingPayload::id,
			ByteBufCodecs.byteArray(PingPayload.MAX_LENGTH), ActorPingPayload::data,
			ActorPingPayload::new);
	*///?}

	//? if >=1.20.6 {
	@Override public Type<ActorPingPayload> type() { return TYPE; }
	//?} elif <1.20.6 {
	/*public ActorPingPayload(FriendlyByteBuf buf)
	{
		this(buf.readUUID(), buf.readInt(), buf.readByteArray(PingPayload.MAX_LENGTH));
	}

	@Override public void write(FriendlyByteBuf buf)
	{
		buf.writeUUID(actor);
		buf.writeInt(pingId);
		buf.writeByteArray(data);
	}

	@Override public ResourceLocation id() { return ID; }
	*///?}
}
