package net.vowless.mocapplayeranimator.network;

//? if >=1.21.11 {
/*import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
*///?} elif <1.21.1 {
/*import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
*///?} elif >=1.21.1 && <1.21.11 {
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
//?}
import net.vowless.mocapplayeranimator.MocapPlayerAnimator;

import java.util.UUID;

/** Server to client: which animations an actor plays, empty for none. */
//? if >=1.21.1 {
public record ActorAnimationsPayload(UUID actor, String animations) implements CustomPacketPayload
//?} elif <1.21.1 {
/*public record ActorAnimationsPayload(UUID actor, String animations) implements Payload
*///?}
{
	//? if >=1.21.11 {
	/*public static final Type<ActorAnimationsPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(MocapPlayerAnimator.MOD_ID, "actor_animations"));
	public static final StreamCodec<ByteBuf, ActorAnimationsPayload> CODEC = StreamCodec.composite(
			UUIDUtil.STREAM_CODEC, ActorAnimationsPayload::actor,
			ByteBufCodecs.stringUtf8(MocapPlayerAnimator.MAX_LENGTH), ActorAnimationsPayload::animations,
			ActorAnimationsPayload::new);
	*///?} elif <1.21.1 {
	/*public static final ResourceLocation ID = new ResourceLocation(MocapPlayerAnimator.MOD_ID, "actor_animations");
	*///?} elif >=1.21.1 && <1.21.11 {
	public static final Type<ActorAnimationsPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MocapPlayerAnimator.MOD_ID, "actor_animations"));
	public static final StreamCodec<ByteBuf, ActorAnimationsPayload> CODEC = StreamCodec.composite(
			UUIDUtil.STREAM_CODEC, ActorAnimationsPayload::actor,
			ByteBufCodecs.stringUtf8(MocapPlayerAnimator.MAX_LENGTH), ActorAnimationsPayload::animations,
			ActorAnimationsPayload::new);
	//?}

	//? if >=1.21.1 {
	@Override public Type<ActorAnimationsPayload> type() { return TYPE; }
	//?} elif <1.21.1 {
	/*public ActorAnimationsPayload(FriendlyByteBuf buf)
	{
		this(buf.readUUID(), buf.readUtf(MocapPlayerAnimator.MAX_LENGTH));
	}

	@Override public void write(FriendlyByteBuf buf)
	{
		buf.writeUUID(actor);
		buf.writeUtf(animations, MocapPlayerAnimator.MAX_LENGTH);
	}

	@Override public ResourceLocation id() { return ID; }
	*///?}
}
