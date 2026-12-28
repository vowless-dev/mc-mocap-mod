package net.vowless.mocapwoodwalkers.mixin;

//? if >=1.21.8 {
import dev.tocraft.walkers.api.PlayerAbilities;
import net.minecraft.server.level.ServerPlayer;
//?} elif <1.21.3 {
/*import net.minecraft.world.entity.player.Player;
*///?} elif >=1.21.3 && <1.21.8 {
/*import net.minecraft.server.level.ServerPlayer;
*///?}
import net.vowless.mocapwoodwalkers.MorphEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if <1.21.8 {
/*import tocraft.walkers.api.PlayerAbilities;
*///?}

@Mixin(value = PlayerAbilities.class, remap = false)
public class PlayerAbilitiesMixin
{
	@Inject(method = "useAbility", at = @At("HEAD"))
	//? if >=1.21.3 {
	private static void beforeUseAbility(ServerPlayer player, CallbackInfo ci)
	//?} elif <1.21.3 {
	/*private static void beforeUseAbility(Player player, CallbackInfo ci)
	*///?}
	{
		MorphEffects.begin(player);
	}

	@Inject(method = "useAbility", at = @At("RETURN"))
	//? if >=1.21.3 {
	private static void afterUseAbility(ServerPlayer player, CallbackInfo ci)
	//?} elif <1.21.3 {
	/*private static void afterUseAbility(Player player, CallbackInfo ci)
	*///?}
	{
		MorphEffects.end(player);
	}
}
