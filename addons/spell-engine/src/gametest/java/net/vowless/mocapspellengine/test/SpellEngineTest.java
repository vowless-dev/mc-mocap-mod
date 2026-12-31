package net.vowless.mocapspellengine.test;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.spell_engine.api.spell.container.SpellContainerHelper;
import net.spell_engine.internals.casting.SpellCast;
import net.spell_engine.internals.casting.SpellCaster;
import net.vowless.mocapspellengine.test.harness.ClientGameTestContext;
import net.vowless.mocapspellengine.test.harness.FabricClientGameTest;
import net.vowless.mocapspellengine.test.harness.TestSingleplayerContext;

/** The player casts a weapon skill that comes with Spell Engine, the actor has to cast it at the same time. */
public class SpellEngineTest implements FabricClientGameTest
{
	private static final String SPELL = "rpg_series:smash";

	@Override public void runTest(ClientGameTestContext ctx)
	{
		ctx.runOnClient((minecraft) -> minecraft.options.pauseOnLostFocus = false);
		try (TestSingleplayerContext world = ctx.worldBuilder().adjustSettings((state) -> state.setAllowCommands(true)).create())
		{
			ctx.waitTicks(100);
			command(ctx, world, "gamemode survival");
			world.getServer().runOnServer((server) ->
			{
				ItemStack sword = new ItemStack(Items.IRON_SWORD);
				SpellContainerHelper.addSpell(server.overworld(), id(SPELL), sword);
				player(server).setItemInHand(InteractionHand.MAIN_HAND, sword);
			});
			ctx.waitTicks(20);
			check(world.getServer().computeOnServer((server) -> casting(player(server)) == null), "player shouldn't cast at first");

			command(ctx, world, "mocap settings recording start_instantly true");
			command(ctx, world, "mocap recording start");
			ctx.waitTicks(30);
			// the jump marks the tick of the cast, the actor has to cast when it jumps (client and server ticks don't always match one to one)
			world.getServer().runOnServer((server) ->
			{
				ServerPlayer player = player(server);
				player.teleportTo(player.getX() + 4, player.getY(), player.getZ());
				((SpellCaster.Player)player).getInteractor().requestCast(id(SPELL), SpellCast.TargetSnapshot.EMPTY);
			});
			ctx.waitTick();
			String cast = world.getServer().computeOnServer((server) -> casting(player(server)));
			System.out.println("SPELL: player casts " + cast);
			check(SPELL.equals(cast), "player should cast " + SPELL + ", got " + cast);
			ctx.waitTicks(60);
			command(ctx, world, "mocap recording stop");
			command(ctx, world, "mocap recording save spell");

			for (int i = 0; i < 2; i++)
			{
				command(ctx, world, "execute positioned ~ ~ ~3 run mocap playback start_at spell ~ ~ ~");
				int castAt = -1, jumpAt = -1;
				double lastX = Double.NaN;
				for (int tick = 0; tick < 80 && (castAt < 0 || jumpAt < 0); tick++)
				{
					double x = world.getServer().computeOnServer((server) -> actor(server).getX());
					if (!Double.isNaN(lastX) && Math.abs(x - lastX) > 2.0 && jumpAt < 0) { jumpAt = tick; }
					lastX = x;
					if (castAt < 0 && SPELL.equals(world.getServer().computeOnServer((server) -> casting(actor(server))))) { castAt = tick; }
					ctx.waitTick();
				}
				System.out.println("SPELL: actor cast " + SPELL + " at tick " + castAt + ", jumped at " + jumpAt);
				check(castAt >= 0 && jumpAt >= 0 && Math.abs(castAt - jumpAt) <= 3, "actor should cast " + SPELL + " when it jumps, got cast " + castAt + ", jump " + jumpAt);
				command(ctx, world, "mocap playback stop_all");
				ctx.waitTicks(3);
			}
		}
		System.out.println("SPELL: test passed");
	}

	private static String casting(ServerPlayer player)
	{
		SpellCast.Process process = ((SpellCaster.Player)player).getInteractor().process();
		return process != null ? process.id().toString() : null;
	}

	//? if >=26.1 {
	private static net.minecraft.resources.Identifier id(String id) { return net.minecraft.resources.Identifier.parse(id); }
	//?} else {
	/*private static net.minecraft.resources.ResourceLocation id(String id) { return net.minecraft.resources.ResourceLocation.tryParse(id); }
	*///?}

	private static ServerPlayer actor(MinecraftServer server)
	{
		return player(server).level().players().stream().filter((p) -> p != player(server)).map((p) -> (ServerPlayer)p).findFirst().orElseThrow(() -> new AssertionError("SPELL FAILED: no actor"));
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
		if (!condition) { throw new AssertionError("SPELL FAILED: " + message); }
	}
}
