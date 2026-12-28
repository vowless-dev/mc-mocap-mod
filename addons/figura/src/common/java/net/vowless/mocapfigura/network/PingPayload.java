package net.vowless.mocapfigura.network;

//? if >=1.20.6 {
import io.netty.buffer.ByteBuf;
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

/** Client to server: the avatar of the player sent a ping. */
//? if >=1.20.6 {
public record PingPayload(int id, byte[] data) implements CustomPacketPayload
//?} elif <1.20.2 {
/*public record PingPayload(int pingId, byte[] data) implements Payload
*///?} elif >=1.20.2 && <1.20.6 {
/*public record PingPayload(int pingId, byte[] data) implements CustomPacketPayload
*///?}
{
	public static final int MAX_LENGTH = 16384; // a lot more than the backend of Figura allows, but packets have a limit
	//? if >=1.21.1 {
	public static final Type<PingPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MocapFigura.MOD_ID, "ping"));
	public static final StreamCodec<ByteBuf, PingPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.INT, PingPayload::id,
			ByteBufCodecs.byteArray(MAX_LENGTH), PingPayload::data,
			PingPayload::new);
	//?} elif <1.20.6 {
	/*public static final ResourceLocation ID = new ResourceLocation(MocapFigura.MOD_ID, "ping");
	*///?} elif =1.20.6 {
	/*public static final Type<PingPayload> TYPE = new Type<>(new ResourceLocation(MocapFigura.MOD_ID, "ping"));
	public static final StreamCodec<ByteBuf, PingPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.INT, PingPayload::id,
			ByteBufCodecs.byteArray(MAX_LENGTH), PingPayload::data,
			PingPayload::new);
	*///?}

	//? if >=1.20.6 {
	@Override public Type<PingPayload> type() { return TYPE; }
	//?} elif <1.20.6 {
	/*public PingPayload(FriendlyByteBuf buf)
	{
		this(buf.readInt(), buf.readByteArray(MAX_LENGTH));
	}

	@Override public void write(FriendlyByteBuf buf)
	{
		buf.writeInt(pingId);
		buf.writeByteArray(data);
	}

	@Override public ResourceLocation id() { return ID; }
	*///?}
}
