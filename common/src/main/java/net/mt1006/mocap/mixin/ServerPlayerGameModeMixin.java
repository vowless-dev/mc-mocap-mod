package net.mt1006.mocap.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.mt1006.mocap.mocap.recording.BlockUseTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// has to be called before other mods, as they may cancel it
@Mixin(value = ServerPlayerGameMode.class, priority = 500)
public class ServerPlayerGameModeMixin
{
	@Inject(method = "useItemOn", at = @At("HEAD"))
	private void atUseItemOn(ServerPlayer player, Level level, ItemStack itemStack, InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir)
	{
		BlockUseTracker.onUseStart(player, itemStack.getItem());
		BlockUseTracker.onBlockUse(player, level, hitResult.getBlockPos());
	}

	@Inject(method = "useItemOn", at = @At("RETURN"))
	private void atUseItemOnEnd(ServerPlayer player, Level level, ItemStack itemStack, InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir)
	{
		BlockUseTracker.onUseEnd();
	}

	@Inject(method = "useItem", at = @At("HEAD"))
	private void atUseItem(ServerPlayer player, Level level, ItemStack itemStack, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir)
	{
		BlockUseTracker.onUseStart(player, itemStack.getItem());
	}

	@Inject(method = "useItem", at = @At("RETURN"))
	private void atUseItemEnd(ServerPlayer player, Level level, ItemStack itemStack, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir)
	{
		BlockUseTracker.onUseEnd();
	}
}
