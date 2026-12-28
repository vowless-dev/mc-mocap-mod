package net.vowless.mocapbettercombat.mixin;

//? if >=1.20.4 {
import net.bettercombat.network.Packets;
//?}
import net.bettercombat.network.ServerNetwork;
//? if <1.20.4 {
/*import net.minecraft.network.FriendlyByteBuf;
*///?}
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
//? if <1.20.4 {
/*import net.minecraft.server.network.ServerGamePacketListenerImpl;
*///?}
import net.vowless.mocapbettercombat.MocapBetterCombat;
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
	@Inject(method = "handleAttackAnimation", at = @At("HEAD"))
	private static void atHandleAttackAnimation(Packets.AttackAnimation packet, MinecraftServer server, ServerPlayer player, CallbackInfo ci)
	//?} elif <1.20.4 {
	/*// receiver of the packet, it has the same name on both loaders
	@Inject(method = "lambda$initializeHandlers$3", at = @At("HEAD"))
	private static void atReceive(MinecraftServer server, ServerPlayer player, ServerGamePacketListenerImpl listener,
								  FriendlyByteBuf buffer, @Coerce Object sender, CallbackInfo ci)
	*///?}
	{
		//? if >=1.20.4 {
		MocapBetterCombat.onAttackAnimation(packet, player);
		//?} elif <1.20.4 {
		/*MocapBetterCombat.onAttackAnimation(buffer, player);
		*///?}
	}
}
