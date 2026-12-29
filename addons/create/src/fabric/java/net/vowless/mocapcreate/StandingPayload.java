//? if >=1.21.11 {
package net.vowless.mocapcreate;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Sent by clients every tick while their player stands on a contraption, see ReportedPosition. */
public record StandingPayload(int entityId, double x, double y, double z) implements CustomPacketPayload
{
	public static final Type<StandingPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(MocapCreate.MOD_ID, "standing"));
	public static final StreamCodec<RegistryFriendlyByteBuf, StandingPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, StandingPayload::entityId, ByteBufCodecs.DOUBLE, StandingPayload::x,
			ByteBufCodecs.DOUBLE, StandingPayload::y, ByteBufCodecs.DOUBLE, StandingPayload::z, StandingPayload::new);

	@Override public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}
}
//?}
