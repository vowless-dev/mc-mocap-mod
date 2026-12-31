package net.vowless.mocapplayeranimator.network;

//? if >=1.21.11 {
/*import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
*///?} elif <1.21.1 {
/*import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
*///?} elif >=1.21.1 && <1.21.11 {
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
//?}
import net.vowless.mocapplayeranimator.MocapPlayerAnimator;

/** Client to server: which animations the player plays now. */
//? if >=1.21.1 {
public record AnimationsPayload(String animations) implements CustomPacketPayload
//?} elif <1.21.1 {
/*public record AnimationsPayload(String animations) implements Payload
*///?}
{
	//? if >=1.21.11 {
	/*public static final Type<AnimationsPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(MocapPlayerAnimator.MOD_ID, "animations"));
	public static final StreamCodec<ByteBuf, AnimationsPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.stringUtf8(MocapPlayerAnimator.MAX_LENGTH), AnimationsPayload::animations,
			AnimationsPayload::new);
	*///?} elif <1.21.1 {
	/*public static final ResourceLocation ID = new ResourceLocation(MocapPlayerAnimator.MOD_ID, "animations");
	*///?} elif >=1.21.1 && <1.21.11 {
	public static final Type<AnimationsPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MocapPlayerAnimator.MOD_ID, "animations"));
	public static final StreamCodec<ByteBuf, AnimationsPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.stringUtf8(MocapPlayerAnimator.MAX_LENGTH), AnimationsPayload::animations,
			AnimationsPayload::new);
	//?}

	//? if >=1.21.1 {
	@Override public Type<AnimationsPayload> type() { return TYPE; }
	//?} elif <1.21.1 {
	/*public AnimationsPayload(FriendlyByteBuf buf)
	{
		this(buf.readUtf(MocapPlayerAnimator.MAX_LENGTH));
	}

	@Override public void write(FriendlyByteBuf buf)
	{
		buf.writeUtf(animations, MocapPlayerAnimator.MAX_LENGTH);
	}

	@Override public ResourceLocation id() { return ID; }
	*///?}
}
