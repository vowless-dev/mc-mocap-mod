package net.vowless.mocapcobblemon.test;

import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.vowless.mocapcobblemon.test.harness.ClientGameTestContext;
import net.vowless.mocapcobblemon.test.harness.FabricClientGameTest;
import net.vowless.mocapcobblemon.test.harness.TestSingleplayerContext;

import java.util.List;

/** A wild Pikachu stands next to the player and the player sends out a Charmander while recording, the playback has to show both to the server and to the client. */
public class CobblemonTest implements FabricClientGameTest
{
	@Override public void runTest(ClientGameTestContext ctx)
	{
		ctx.runOnClient((minecraft) -> minecraft.options.pauseOnLostFocus = false);
		try (TestSingleplayerContext world = ctx.worldBuilder().adjustSettings((state) -> state.setAllowCommands(true)).create())
		{
			ctx.waitTicks(100);
			command(ctx, world, "gamerule doMobSpawning false");
			command(ctx, world, "gamerule doPokemonSpawning false");
			command(ctx, world, "kill @e[type=cobblemon:pokemon]");
			command(ctx, world, "mocap settings recording start_instantly true");
			command(ctx, world, "mocap settings recording track_entities @vehicles;@projectiles;@items;cobblemon:pokemon");
			command(ctx, world, "mocap recording start");
			ctx.waitTicks(20);
			world.getServer().runOnServer((server) ->
			{
				ServerPlayer player = player(server);
				Pokemon pikachu = species("pikachu").create(10);
				PokemonEntity entity = new PokemonEntity(player.level(), pikachu, com.cobblemon.mod.common.CobblemonEntities.POKEMON);
				entity.moveTo(player.getX() + 2, player.getY(), player.getZ(), 0, 0);
				player.level().addFreshEntity(entity);

				Pokemon charmander = species("charmander").create(10);
				com.cobblemon.mod.common.Cobblemon.INSTANCE.getStorage().getParty(player).add(charmander);
				charmander.sendOut((net.minecraft.server.level.ServerLevel)player.level(), player.position().add(-2, 0, 0), null, (e) -> kotlin.Unit.INSTANCE);
			});
			ctx.waitTicks(80);
			command(ctx, world, "mocap recording stop");
			command(ctx, world, "mocap recording save pokemon");
			world.getServer().runOnServer((server) ->
			{
				pokemon(server, player(server)).forEach(Entity::discard);
				com.cobblemon.mod.common.Cobblemon.INSTANCE.getStorage().getParty(player(server)).clearParty();
			});
			ctx.waitTicks(5);

			command(ctx, world, "execute positioned ~ ~ ~5 run mocap playback start_at pokemon ~ ~ ~");
			ctx.waitTicks(60);
			List<String> server = world.getServer().computeOnServer((s) -> pokemon(s, player(s)).stream().filter((e) -> e.getTags().contains("mocap_entity")).map((e) -> ((PokemonEntity)e).getPokemon().getSpecies().getName()).toList());
			List<String> client = ctx.computeOnClient((minecraft) -> clientPokemon(minecraft));
			check(world.getServer().computeOnServer((s) -> pokemon(s, player(s)).stream().filter((e) -> e.getTags().contains("mocap_entity")).allMatch((e) -> ((PokemonEntity)e).isBusy())), "Pokemon of the playback should be busy, so they can't be battled");
			System.out.println("POKEMON: during the playback the server has " + server + ", the client sees " + client);
			check(server.size() == 2 && server.stream().anyMatch("pikachu"::equalsIgnoreCase) && server.stream().anyMatch("charmander"::equalsIgnoreCase), "server should have the recorded Pikachu and Charmander, got " + server);
			check(client.size() == 2 && client.stream().anyMatch("pikachu"::equalsIgnoreCase) && client.stream().anyMatch("charmander"::equalsIgnoreCase), "client should see the recorded Pikachu and Charmander, got " + client);
			command(ctx, world, "mocap playback stop_all");
			ctx.waitTicks(10);
		}
		System.out.println("POKEMON: test passed");
	}

	private static com.cobblemon.mod.common.pokemon.Species species(String name)
	{
		//? if >=1.21.1 {
		return PokemonSpecies.getByName(name);
		//?} else {
		/*return PokemonSpecies.INSTANCE.getByName(name);
		*///?}
	}

	private static List<Entity> pokemon(MinecraftServer server, Entity near)
	{
		return server.overworld().getEntities((Entity)null, new AABB(near.blockPosition()).inflate(32), (e) -> e instanceof PokemonEntity);
	}

	private static List<String> clientPokemon(Minecraft minecraft)
	{
		return minecraft.level.getEntities((Entity)null, new AABB(minecraft.player.blockPosition()).inflate(32), (e) -> e instanceof PokemonEntity)
				.stream().map((e) -> ((PokemonEntity)e).getPokemon().getSpecies().getName()).toList();
	}

	private static ServerPlayer player(MinecraftServer server)
	{
		return server.getPlayerList().getPlayers().get(0);
	}

	private static void command(ClientGameTestContext ctx, TestSingleplayerContext world, String command)
	{
		world.getServer().runOnServer((server) -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "execute as @a[limit=1] at @s run " + command));
		ctx.waitTick();
	}

	private static void check(boolean condition, String message)
	{
		if (!condition) { throw new AssertionError("POKEMON FAILED: " + message); }
	}
}
