package net.vowless.mocapspellengine.mixin;

import net.minecraft.world.entity.player.Player;
import net.spell_engine.internals.casting.SpellCast;
import net.spell_engine.internals.casting.SpellCastInteractor;
import net.vowless.mocapspellengine.SpellSignal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The signals a client sends to cast, aim and end spells all go through here on the server. */
@Mixin(value = SpellCastInteractor.class, remap = false)
public class InteractorMixin
{
	@Shadow @Final private Player player;

	//? if >=26.1 {
	@Inject(method = "requestCast", at = @At("HEAD"))
	private void mocap$onCast(net.minecraft.resources.Identifier spellId, SpellCast.TargetSnapshot snapshot, CallbackInfo ci)
	{
		SpellSignal.record(player, SpellSignal.Type.CAST, spellId.toString(), snapshot);
	}

	@Inject(method = "submitTargets", at = @At("HEAD"))
	private void mocap$onTargets(net.minecraft.resources.Identifier spellId, SpellCast.TargetSnapshot snapshot, CallbackInfo ci)
	{
		SpellSignal.record(player, SpellSignal.Type.TARGETS, spellId.toString(), snapshot);
	}

	@Inject(method = "requestEnd", at = @At("HEAD"))
	private void mocap$onEnd(net.minecraft.resources.Identifier spellId, SpellCast.TargetSnapshot snapshot, CallbackInfo ci)
	{
		SpellSignal.record(player, SpellSignal.Type.END, spellId.toString(), snapshot);
	}
	//?} else {
	/*@Inject(method = "requestCast", at = @At("HEAD"))
	private void mocap$onCast(net.minecraft.resources.ResourceLocation spellId, SpellCast.TargetSnapshot snapshot, CallbackInfo ci)
	{
		SpellSignal.record(player, SpellSignal.Type.CAST, spellId.toString(), snapshot);
	}

	@Inject(method = "submitTargets", at = @At("HEAD"))
	private void mocap$onTargets(net.minecraft.resources.ResourceLocation spellId, SpellCast.TargetSnapshot snapshot, CallbackInfo ci)
	{
		SpellSignal.record(player, SpellSignal.Type.TARGETS, spellId.toString(), snapshot);
	}

	@Inject(method = "requestEnd", at = @At("HEAD"))
	private void mocap$onEnd(net.minecraft.resources.ResourceLocation spellId, SpellCast.TargetSnapshot snapshot, CallbackInfo ci)
	{
		SpellSignal.record(player, SpellSignal.Type.END, spellId.toString(), snapshot);
	}
	*///?}
}
