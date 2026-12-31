package net.vowless.mocapspellengine;

import net.minecraft.world.entity.player.Player;
import net.spell_engine.internals.casting.SpellCaster;
import net.spell_engine.internals.container.SpellContainerSource;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Spell Engine updates the spells and casts of players in their own tick, which is driven by their connection.
 * Actors don't have one, so their spells are worked out before each signal and their casts are ticked from here.
 */
public class SpellPlayback
{
	private static final int IDLE_TICKS = 100; // casts are ticked a bit longer than they last, for channeled spells
	private static final Map<Player, Integer> actors = Collections.synchronizedMap(new WeakHashMap<>());

	static void beforeSignal(Player actor)
	{
		SpellContainerSource.setDirty(actor, SpellContainerSource.MAIN_HAND);
		SpellContainerSource.setDirty(actor, SpellContainerSource.OFF_HAND);
		SpellContainerSource.update(actor);
		((SpellCaster.Player)actor).getInteractor().invalidateOptions();
		actors.put(actor, IDLE_TICKS);
	}

	public static void onEndTick()
	{
		synchronized (actors)
		{
			actors.entrySet().removeIf((entry) ->
			{
				Player actor = entry.getKey();
				if (actor.isRemoved()) { return true; }
				SpellCaster.Player caster = (SpellCaster.Player)actor;
				caster.getInteractor().tick();
				if (caster.getInteractor().process() != null) { entry.setValue(IDLE_TICKS); return false; }
				entry.setValue(entry.getValue() - 1);
				return entry.getValue() <= 0;
			});
		}
	}

	public static void onServerStop()
	{
		actors.clear();
	}
}
