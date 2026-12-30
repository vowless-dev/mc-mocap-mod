package net.vowless.mocapessential.network;

//? if >=1.21.11 {
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
//?} elif <1.21.1 {
/*import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
*///?} elif >=1.21.1 && <1.21.11 {
/*import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
*///?}
import net.vowless.mocapessential.MocapEssential;

import java.util.UUID;

/** Server to client: what an actor wears, empty for nothing. */
//? if >=1.21.1 {
public record ActorOutfitPayload(UUID actor, String outfit) implements CustomPacketPayload
//?} elif <1.21.1 {
/*public record ActorOutfitPayload(UUID actor, String outfit) implements Payload
*///?}
{
	//? if >=1.21.11 {
	public static final Type<ActorOutfitPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(MocapEssential.MOD_ID, "actor_outfit"));
	public static final StreamCodec<ByteBuf, ActorOutfitPayload> CODEC = StreamCodec.composite(
			UUIDUtil.STREAM_CODEC, ActorOutfitPayload::actor,
			ByteBufCodecs.stringUtf8(MocapEssential.MAX_OUTFIT_LENGTH), ActorOutfitPayload::outfit,
			ActorOutfitPayload::new);
	//?} elif <1.21.1 {
	/*public static final ResourceLocation ID = new ResourceLocation(MocapEssential.MOD_ID, "actor_outfit");
	*///?} elif >=1.21.1 && <1.21.11 {
	/*public static final Type<ActorOutfitPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MocapEssential.MOD_ID, "actor_outfit"));
	public static final StreamCodec<ByteBuf, ActorOutfitPayload> CODEC = StreamCodec.composite(
			UUIDUtil.STREAM_CODEC, ActorOutfitPayload::actor,
			ByteBufCodecs.stringUtf8(MocapEssential.MAX_OUTFIT_LENGTH), ActorOutfitPayload::outfit,
			ActorOutfitPayload::new);
	*///?}

	//? if >=1.21.1 {
	@Override public Type<ActorOutfitPayload> type() { return TYPE; }
	//?} elif <1.21.1 {
	/*public ActorOutfitPayload(FriendlyByteBuf buf)
	{
		this(buf.readUUID(), buf.readUtf(MocapEssential.MAX_OUTFIT_LENGTH));
	}

	@Override public void write(FriendlyByteBuf buf)
	{
		buf.writeUUID(actor);
		buf.writeUtf(outfit, MocapEssential.MAX_OUTFIT_LENGTH);
	}

	@Override public ResourceLocation id() { return ID; }
	*///?}
}
