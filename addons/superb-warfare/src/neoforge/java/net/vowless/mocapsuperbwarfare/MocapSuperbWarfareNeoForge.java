package net.vowless.mocapsuperbwarfare;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

@Mod(MocapSuperbWarfare.MOD_ID)
public class MocapSuperbWarfareNeoForge
{
	public MocapSuperbWarfareNeoForge()
	{
		if (!net.neoforged.fml.ModList.get().isLoaded("superbwarfare")) { return; }
		MocapSuperbWarfare.init();
		NeoForge.EVENT_BUS.addListener(MocapSuperbWarfareNeoForge::onDamage);
		NeoForge.EVENT_BUS.addListener(MocapSuperbWarfareNeoForge::onEntityJoin);
		NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> GunPlayback.onServerStop());
	}

	private static void onDamage(LivingIncomingDamageEvent event)
	{
		if (!event.getEntity().level().isClientSide() && !GunPlayback.canHurt(event.getSource().getEntity())) { event.setCanceled(true); }
	}

	/** Mocap also records bullets as entities, but actors fire real ones. */
	private static void onEntityJoin(EntityJoinLevelEvent event)
	{
		Entity entity = event.getEntity();
		if (!event.getLevel().isClientSide() && entity instanceof Projectile projectile && entity.getTags().contains("mocap_entity")
				&& BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getNamespace().equals("superbwarfare")
				&& GunPlayback.isActor(projectile.getOwner())) { event.setCanceled(true); }
	}
}
