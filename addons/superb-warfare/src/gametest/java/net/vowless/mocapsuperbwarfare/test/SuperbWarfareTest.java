package net.vowless.mocapsuperbwarfare.test;

import com.atsuishio.superbwarfare.data.gun.GunData;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.vowless.mocapsuperbwarfare.test.harness.ClientGameTestContext;
import net.vowless.mocapsuperbwarfare.test.harness.FabricClientGameTest;
import net.vowless.mocapsuperbwarfare.test.harness.TestSingleplayerContext;

import java.util.List;

/** The player fires a Glock once while recording, the actor has to fire a real bullet at the same time. */
public class SuperbWarfareTest implements FabricClientGameTest
{
	@Override public void runTest(ClientGameTestContext ctx)
	{
		ctx.runOnClient((minecraft) -> minecraft.options.pauseOnLostFocus = false);
		try (TestSingleplayerContext world = ctx.worldBuilder().adjustSettings((state) -> state.setAllowCommands(true)).create())
		{
			ctx.waitTicks(100);
			command(ctx, world, "mocap settings recording start_instantly true");
			world.getServer().runOnServer((server) ->
			{
				//? if >=1.21.1 {
				ItemStack glock = new ItemStack(BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse("superbwarfare:glock_17")));
				//?} else {
				/*ItemStack glock = new ItemStack(BuiltInRegistries.ITEM.get(new net.minecraft.resources.ResourceLocation("superbwarfare:glock_17")));
				*///?}
				GunData.from(glock).ammo.set(10);
				player(server).setItemInHand(InteractionHand.MAIN_HAND, glock);
			});
			command(ctx, world, "mocap recording start");
			ctx.waitTicks(30);
			// the jump marks the tick of the shot, the actor has to fire when it jumps (client and server ticks don't always match one to one)
			world.getServer().runOnServer((server) ->
			{
				ServerPlayer player = player(server);
				player.teleportTo(player.getX() + 4, player.getY(), player.getZ());
				GunData.from(player.getMainHandItem()).shoot(player, 0.0, false, null);
			});
			ctx.waitTick();
			int fired = world.getServer().computeOnServer((server) -> bullets(server, player(server)).size());
			System.out.println("GUN: player fired " + fired + " bullets");
			check(fired > 0, "player should fire a bullet");
			ctx.waitTicks(40);
			command(ctx, world, "mocap recording stop");
			command(ctx, world, "mocap recording save gun");
			command(ctx, world, "kill @e[type=!player]");

			for (int i = 0; i < 2; i++)
			{
				command(ctx, world, "execute positioned ~ ~ ~3 run mocap playback start_at gun ~ ~ ~");
				int firedAt = -1, jumpAt = -1;
				double lastX = Double.NaN;
				for (int tick = 0; tick < 80 && (firedAt < 0 || jumpAt < 0); tick++)
				{
					double x = world.getServer().computeOnServer((server) -> actor(server).getX());
					if (!Double.isNaN(lastX) && Math.abs(x - lastX) > 2.0 && jumpAt < 0) { jumpAt = tick; }
					lastX = x;
					if (firedAt < 0 && world.getServer().computeOnServer((server) -> !bullets(server, actor(server)).isEmpty())) { firedAt = tick; }
					ctx.waitTick();
				}
				System.out.println("GUN: actor fired at tick " + firedAt + ", jumped at " + jumpAt);
				check(firedAt >= 0 && jumpAt >= 0 && Math.abs(firedAt - jumpAt) <= 3, "actor should fire a real bullet when it jumps, got shot " + firedAt + ", jump " + jumpAt);
				command(ctx, world, "mocap playback stop_all");
				command(ctx, world, "kill @e[type=!player]");
				ctx.waitTicks(3);
			}
		}
		System.out.println("GUN: test passed");
	}

	private static List<Entity> bullets(MinecraftServer server, Entity owner)
	{
		return server.overworld().getEntities((Entity)null, new AABB(owner.blockPosition()).inflate(64), (e) -> e instanceof Projectile projectile
				&& projectile.getOwner() == owner && BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace().equals("superbwarfare"));
	}

	private static ServerPlayer actor(MinecraftServer server)
	{
		return player(server).level().players().stream().filter((p) -> p != player(server)).map((p) -> (ServerPlayer)p).findFirst().orElseThrow(() -> new AssertionError("GUN FAILED: no actor"));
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
		if (!condition) { throw new AssertionError("GUN FAILED: " + message); }
	}
}
