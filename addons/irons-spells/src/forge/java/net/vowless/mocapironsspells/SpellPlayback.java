package net.vowless.mocapironsspells;

import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.network.casting.OnCastStartedPacket;
import io.redspace.ironsspellbooks.setup.PacketDistributor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.mt1006.mocap.api.v1.extension.MocapSetting;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Casts spells with actors like Iron's Spells does it for players, but without checking mana, cooldowns and learned spells. */
public class SpellPlayback
{
	private static final int LAST_TICKS = 2;
	private static final int TICKS_AFTER_END = 200; // projectiles can still fly after the end of the playback
	static MocapSetting<Boolean> spellsHurt;
	private static final Map<Entity, Actor> actors = new HashMap<>();
	private static final List<Runnable> actions = new ArrayList<>();

	/** Actions wait for the end of the tick, when the actor already has the recorded position and rotation. */
	static void add(ServerPlayer actor, MocapActionContext ctx, Runnable action)
	{
		actors.computeIfAbsent(actor, (a) -> new Actor()).ctx = ctx;
		actions.add(action);
	}

	/** Has to be called after mocap moved its actors. */
	static void onEndTick()
	{
		List<Runnable> currentActions = List.copyOf(actions);
		actions.clear();
		currentActions.forEach(Runnable::run);
		actors.entrySet().removeIf((entry) -> entry.getKey().isRemoved() && ++entry.getValue().ticksAfterEnd > TICKS_AFTER_END);
	}

	static void onServerStop()
	{
		actors.clear();
		actions.clear();
	}

	static boolean isActor(@Nullable Entity entity)
	{
		return entity != null && actors.containsKey(entity);
	}

	static boolean canHurt(@Nullable Entity attacker)
	{
		Actor actor = attacker != null ? actors.get(attacker) : null;
		return actor == null || spellsHurt.get(actor.ctx);
	}

	static void cast(ServerPlayer actor, String spellId, int level)
	{
		AbstractSpell spell = SpellRegistry.getSpell(spellId);
		if (actor.isRemoved() || spell == SpellRegistry.none()) { return; }

		MagicData data = MagicData.getPlayerMagicData(actor);
		data.resetCastingState();
		if (!spell.checkPreCastConditions(actor.level(), level, actor, data)) { return; } // for example there's no target anymore

		data.initiateCast(spell, level, spell.getEffectiveCastTime(level, actor), CastSource.COMMAND, "mainhand");
		data.setPlayerCastingItem(actor.getMainHandItem());
		spell.onServerPreCast(actor.level(), level, actor, data);
		PacketDistributor.sendToPlayersTrackingEntity(actor, new OnCastStartedPacket(actor.getUUID(), spellId, level));
	}

	/** In the last ticks it's finished by Iron's Spells. */
	static void stopCasting(ServerPlayer actor)
	{
		MagicData data = MagicData.getPlayerMagicData(actor);
		if (actor.isRemoved() || !data.isCasting() || data.getCastDurationRemaining() <= LAST_TICKS) { return; }
		SpellRegistry.getSpell(data.getCastingSpellId()).onServerCastComplete(actor.level(), data.getCastingSpellLevel(), actor, data, true);
	}

	private static class Actor
	{
		private MocapActionContext ctx;
		private int ticksAfterEnd = 0;
	}
}
