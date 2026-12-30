package net.vowless.mocapessential.network;

//? if >=1.21.11 {
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
//?} elif <1.21.1 {
/*import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
*///?} elif >=1.21.1 && <1.21.11 {
/*import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
*///?}
import net.vowless.mocapessential.MocapEssential;

/** Client to server: what the player wears now. */
//? if >=1.21.1 {
public record OutfitPayload(String outfit) implements CustomPacketPayload
//?} elif <1.21.1 {
/*public record OutfitPayload(String outfit) implements Payload
*///?}
{
	//? if >=1.21.11 {
	public static final Type<OutfitPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(MocapEssential.MOD_ID, "outfit"));
	public static final StreamCodec<ByteBuf, OutfitPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.stringUtf8(MocapEssential.MAX_OUTFIT_LENGTH), OutfitPayload::outfit,
			OutfitPayload::new);
	//?} elif <1.21.1 {
	/*public static final ResourceLocation ID = new ResourceLocation(MocapEssential.MOD_ID, "outfit");
	*///?} elif >=1.21.1 && <1.21.11 {
	/*public static final Type<OutfitPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MocapEssential.MOD_ID, "outfit"));
	public static final StreamCodec<ByteBuf, OutfitPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.stringUtf8(MocapEssential.MAX_OUTFIT_LENGTH), OutfitPayload::outfit,
			OutfitPayload::new);
	*///?}

	//? if >=1.21.1 {
	@Override public Type<OutfitPayload> type() { return TYPE; }
	//?} elif <1.21.1 {
	/*public OutfitPayload(FriendlyByteBuf buf)
	{
		this(buf.readUtf(MocapEssential.MAX_OUTFIT_LENGTH));
	}

	@Override public void write(FriendlyByteBuf buf)
	{
		buf.writeUtf(outfit, MocapEssential.MAX_OUTFIT_LENGTH);
	}

	@Override public ResourceLocation id() { return ID; }
	*///?}
}
