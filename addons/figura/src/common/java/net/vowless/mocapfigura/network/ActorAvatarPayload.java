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

import java.util.Optional;
import java.util.UUID;

/**
 * Server to client: whose avatar an actor wears, empty if it shouldn't have one.
 * @param reset loads the avatar again if the actor already has it
 */
//? if >=1.20.2 {
public record ActorAvatarPayload(UUID actor, Optional<UUID> player, boolean reset) implements CustomPacketPayload
//?} elif <1.20.2 {
/*public record ActorAvatarPayload(UUID actor, Optional<UUID> player, boolean reset) implements Payload
*///?}
{
	//? if >=1.21.1 {
	public static final Type<ActorAvatarPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MocapFigura.MOD_ID, "actor_avatar"));
	public static final StreamCodec<ByteBuf, ActorAvatarPayload> CODEC = StreamCodec.composite(
			UUIDUtil.STREAM_CODEC, ActorAvatarPayload::actor,
			ByteBufCodecs.optional(UUIDUtil.STREAM_CODEC), ActorAvatarPayload::player,
			ByteBufCodecs.BOOL, ActorAvatarPayload::reset,
			ActorAvatarPayload::new);
	//?} elif <1.20.6 {
	/*public static final ResourceLocation ID = new ResourceLocation(MocapFigura.MOD_ID, "actor_avatar");
	*///?} elif =1.20.6 {
	/*public static final Type<ActorAvatarPayload> TYPE = new Type<>(new ResourceLocation(MocapFigura.MOD_ID, "actor_avatar"));
	public static final StreamCodec<ByteBuf, ActorAvatarPayload> CODEC = StreamCodec.composite(
			UUIDUtil.STREAM_CODEC, ActorAvatarPayload::actor,
			ByteBufCodecs.optional(UUIDUtil.STREAM_CODEC), ActorAvatarPayload::player,
			ByteBufCodecs.BOOL, ActorAvatarPayload::reset,
			ActorAvatarPayload::new);
	*///?}

	//? if >=1.20.6 {
	@Override public Type<ActorAvatarPayload> type() { return TYPE; }
	//?} elif <1.20.6 {
	/*public ActorAvatarPayload(FriendlyByteBuf buf)
	{
		this(buf.readUUID(), buf.readOptional(FriendlyByteBuf::readUUID), buf.readBoolean());
	}

	@Override public void write(FriendlyByteBuf buf)
	{
		buf.writeUUID(actor);
		buf.writeOptional(player, FriendlyByteBuf::writeUUID);
		buf.writeBoolean(reset);
	}

	@Override public ResourceLocation id() { return ID; }
	*///?}
}
