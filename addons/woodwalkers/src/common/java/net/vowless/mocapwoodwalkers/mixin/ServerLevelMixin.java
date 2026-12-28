package net.vowless.mocapwoodwalkers.mixin;

import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
//? if <1.21.5 {
/*import net.minecraft.world.entity.player.Player;
*///?}
import net.minecraft.world.phys.Vec3;
import net.vowless.mocapwoodwalkers.MorphEffects;
import net.vowless.mocapwoodwalkers.MorphEvent;
import net.vowless.mocapwoodwalkers.MorphParticles;
import net.vowless.mocapwoodwalkers.MorphSound;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
public class ServerLevelMixin
{
	//? if >=1.21.5 {
	@Inject(method = "playSeededSound(Lnet/minecraft/world/entity/Entity;DDDLnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFJ)V", at = @At("HEAD"))
	private void atPlaySound(@Nullable Entity except, double x, double y, double z, Holder<SoundEvent> sound, SoundSource category,
	//?} elif <1.21.5 {
	/*@Inject(method = "playSeededSound(Lnet/minecraft/world/entity/player/Player;DDDLnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFJ)V", at = @At("HEAD"))
	private void atPlaySound(@Nullable Player except, double x, double y, double z, Holder<SoundEvent> sound, SoundSource category,
	*///?}
							 float volume, float pitch, long seed, CallbackInfo ci)
	{
		Vec3 pos = new Vec3(x, y, z);
		MorphEffects.addNear(pos, () -> new MorphSound(sound, category, pos, volume, pitch));
	}

	//? if >=1.21.5 {
	@Inject(method = "playSeededSound(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFJ)V", at = @At("HEAD"))
	private void atPlayEntitySound(@Nullable Entity except, Entity entity, Holder<SoundEvent> sound, SoundSource category,
	//?} elif <1.21.5 {
	/*@Inject(method = "playSeededSound(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFJ)V", at = @At("HEAD"))
	private void atPlayEntitySound(@Nullable Player except, Entity entity, Holder<SoundEvent> sound, SoundSource category,
	*///?}
								   float volume, float pitch, long seed, CallbackInfo ci)
	{
		if (MorphEffects.isSource(entity)) { MorphEffects.add(() -> new MorphSound(sound, category, entity.position(), volume, pitch)); }
	}

	@Inject(method = "broadcastEntityEvent", at = @At("HEAD"))
	private void atEntityEvent(Entity entity, byte event, CallbackInfo ci)
	{
		if (MorphEffects.isSource(entity)) { MorphEffects.add(() -> new MorphEvent(event)); }
	}

	@Inject(method = "sendParticles(Lnet/minecraft/core/particles/ParticleOptions;DDDIDDDD)I", at = @At("HEAD"))
	private void atSendParticles(ParticleOptions particle, double x, double y, double z, int count, double spreadX, double spreadY,
								 double spreadZ, double speed, CallbackInfoReturnable<Integer> cir)
	{
		if (!(particle instanceof SimpleParticleType type)) { return; }
		MorphEffects.add(() -> new MorphParticles(type, new Vec3(x, y, z), count, new Vec3(spreadX, spreadY, spreadZ), speed));
	}
}
