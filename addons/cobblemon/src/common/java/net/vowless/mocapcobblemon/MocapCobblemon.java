package net.vowless.mocapcobblemon;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import net.minecraft.world.entity.Entity;

/**
 * Pokemon are recorded like other mobs (add cobblemon:pokemon to track_entities). Cobblemon removes a Pokemon that has an owner
 * but isn't in the party or PC of that owner, which is what the copy of a sent out Pokemon is. So copies in playbacks get no owner,
 * and a busy lock, so nobody can battle or catch them.
 */
public class MocapCobblemon
{
	public static final String MOD_ID = "mocap_cobblemon";
	private static final Object PLAYBACK_LOCK = new Object();

	public static void onEntityLoad(Entity entity)
	{
		if (!(entity instanceof PokemonEntity pokemon) || entity.level().isClientSide() || !entity.getTags().contains("mocap_entity")) { return; }
		if (pokemon.getOwnerUUID() != null) { pokemon.setOwnerUUID(null); }
		if (!pokemon.getBusyLocks().contains(PLAYBACK_LOCK)) { pokemon.getBusyLocks().add(PLAYBACK_LOCK); }
	}
}
