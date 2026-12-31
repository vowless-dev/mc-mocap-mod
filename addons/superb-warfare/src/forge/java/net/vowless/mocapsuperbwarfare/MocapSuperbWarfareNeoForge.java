//? if <1.20.2 {
/*package net.vowless.mocapsuperbwarfare;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.fml.common.Mod;

@Mod(MocapSuperbWarfare.MOD_ID)
public class MocapSuperbWarfareNeoForge
{
	public MocapSuperbWarfareNeoForge()
	{
		if (!net.minecraftforge.fml.ModList.get().isLoaded("superbwarfare")) { return; }
		MocapSuperbWarfare.init();
		MinecraftForge.EVENT_BUS.addListener(MocapSuperbWarfareNeoForge::onAttack);
		MinecraftForge.EVENT_BUS.addListener(MocapSuperbWarfareNeoForge::onEntityJoin);
		MinecraftForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> GunPlayback.onServerStop());
	}

	private static void onAttack(LivingAttackEvent event)
	{
		if (!event.getEntity().level().isClientSide() && !GunPlayback.canHurt(event.getSource().getEntity())) { event.setCanceled(true); }
	}

	/^* Mocap also records bullets as entities, but actors fire real ones. ^/
	private static void onEntityJoin(EntityJoinLevelEvent event)
	{
		Entity entity = event.getEntity();
		if (!event.getLevel().isClientSide() && entity instanceof Projectile projectile && entity.getTags().contains("mocap_entity")
				&& BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getNamespace().equals("superbwarfare")
				&& GunPlayback.isActor(projectile.getOwner())) { event.setCanceled(true); }
	}
}

*///?}
