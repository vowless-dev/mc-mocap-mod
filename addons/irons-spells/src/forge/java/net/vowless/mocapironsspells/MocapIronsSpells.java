package net.vowless.mocapironsspells;

import io.redspace.ironsspellbooks.api.events.SpellDamageEvent;
import io.redspace.ironsspellbooks.api.events.SpellPreCastEvent;
import io.redspace.ironsspellbooks.entity.mobs.IMagicSummon;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.mt1006.mocap.api.v1.MocapAPI;
import net.mt1006.mocap.api.v1.extension.MocapExtension;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.TickEvent;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Records spells of Iron's Spells 'n Spellbooks and casts them with actors. */
@Mod(MocapIronsSpells.MOD_ID)
public class MocapIronsSpells
{
	public static final String MOD_ID = "mocap_irons_spells";
	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	private static @Nullable MocapExtension extension = null;

	public MocapIronsSpells()
	{
		if (!net.minecraftforge.fml.ModList.get().isLoaded("irons_spellbooks")) { return; }
		MocapAPI.executeAfterInit(() ->
		{
			extension = MocapAPI.registerExtension(MOD_ID, (short)1);
			if (extension == null) { LOGGER.error("Failed to register mocap extension!"); return; }
			SpellPlayback.spellsHurt = extension.createSettings("irons_spells", "Iron's Spells")
					.addBoolean("spells_hurt", true, "Spells of actors hurt mobs and players");
			extension.registerAction(0, (reader, data) -> new CastAction(reader));
			extension.registerStateAction(1, (reader, data) -> new CastingState(reader), CastingState::fromEntity);
		});

		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, MocapIronsSpells::onPreCast); // after other mods, as they can cancel it
		MinecraftForge.EVENT_BUS.addListener(MocapIronsSpells::onDamage);
		MinecraftForge.EVENT_BUS.addListener(MocapIronsSpells::onEntityJoin);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, MocapIronsSpells::onTick); // after mocap
		MinecraftForge.EVENT_BUS.addListener(MocapIronsSpells::onServerStopped);
	}

	private static void onPreCast(SpellPreCastEvent event)
	{
		if (extension == null || event.isCanceled() || event.getEntity().level().isClientSide() || !extension.isRecordingActive()) { return; }
		extension.findRecordingByRecordedPlayer(event.getEntity())
				.forEach((recording) -> recording.addAction(new CastAction(event.getSpellId(), event.getSpellLevel())));
	}

	private static void onDamage(SpellDamageEvent event)
	{
		if (!SpellPlayback.canHurt(event.getSpellDamageSource().getEntity())) { event.setCanceled(true); }
	}

	/** Mocap also records projectiles and summoned mobs. Actors fire real projectiles, but mobs would stay after the playback. */
	private static void onEntityJoin(EntityJoinLevelEvent event)
	{
		if (event.getLevel().isClientSide()) { return; }
		Entity entity = event.getEntity();
		boolean isRecorded = entity.getTags().contains("mocap_entity");
		boolean isSpell = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getNamespace().equals("irons_spellbooks");

		if (isRecorded && isSpell && entity instanceof Projectile projectile && SpellPlayback.isActor(projectile.getOwner())) { event.setCanceled(true); }
		else if (!isRecorded && entity instanceof IMagicSummon summon && SpellPlayback.isActor(summon.getSummoner())) { event.setCanceled(true); }
	}

	private static void onTick(TickEvent.ServerTickEvent event)
	{
		if (event.phase == TickEvent.Phase.END) { SpellPlayback.onEndTick(); }
	}

	private static void onServerStopped(ServerStoppedEvent event)
	{
		SpellPlayback.onServerStop();
	}
}
