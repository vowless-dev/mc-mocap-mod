package net.vowless.mocapcombatroll.mixin;

//? if >=1.21.1 {
import net.combat_roll.network.Packets;
import net.combat_roll.network.ServerNetwork;
//?} elif <1.20.4 {
/*import net.combatroll.network.ServerNetwork;
import net.minecraft.network.FriendlyByteBuf;
*///?} elif =1.20.4 {
/*import net.combatroll.network.Packets;
import net.combatroll.network.ServerNetwork;
*///?}
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
//? if <1.20.4 {
/*import net.minecraft.server.network.ServerGamePacketListenerImpl;
*///?}
import net.vowless.mocapcombatroll.MocapCombatRoll;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if <1.20.4 {
/*import org.spongepowered.asm.mixin.injection.Coerce;
*///?}
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ServerNetwork.class, remap = false)
public class ServerNetworkMixin
{
	//? if >=1.20.4 {
	@Inject(method = "handleRollPublish", at = @At("HEAD"))
	private static void atHandleRollPublish(Packets.RollPublish packet, MinecraftServer server, ServerPlayer player, CallbackInfo ci)
	//?} elif <1.20.4 {
	/*// receiver of the packet, it has the same name on both loaders
	@Inject(method = "lambda$initializeHandlers$5", at = @At("HEAD"))
	private static void atReceive(MinecraftServer server, ServerPlayer player, ServerGamePacketListenerImpl listener,
								  FriendlyByteBuf buffer, @Coerce Object sender, CallbackInfo ci)
	*///?}
	{
		//? if >=1.20.4 {
		MocapCombatRoll.onRollPublish(packet, player);
		//?} elif <1.20.4 {
		/*MocapCombatRoll.onRollPublish(buffer, player);
		*///?}
	}
}
