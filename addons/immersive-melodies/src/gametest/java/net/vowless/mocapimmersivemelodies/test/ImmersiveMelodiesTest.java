package net.vowless.mocapimmersivemelodies.test;

import immersive_melodies.Items;
import immersive_melodies.item.InstrumentItem;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.vowless.mocapimmersivemelodies.test.harness.ClientGameTestContext;
import net.vowless.mocapimmersivemelodies.test.harness.FabricClientGameTest;
import net.vowless.mocapimmersivemelodies.test.harness.TestSingleplayerContext;

/** The player plays a song that started 5 ticks before, the actor has to be at the same point of the song even when the playback starts much later. */
public class ImmersiveMelodiesTest implements FabricClientGameTest
{
	@Override public void runTest(ClientGameTestContext ctx)
	{
		ctx.runOnClient((minecraft) -> minecraft.options.pauseOnLostFocus = false);
		try (TestSingleplayerContext world = ctx.worldBuilder().adjustSettings((state) -> state.setAllowCommands(true)).create())
		{
			ctx.waitTicks(100);
			command(ctx, world, "mocap settings recording start_instantly true");
			command(ctx, world, "mocap recording start");
			ctx.waitTicks(20);
			world.getServer().runOnServer((server) ->
			{
				ItemStack lute = new ItemStack(Items.LUTE.get());
				setStart(lute, server.overworld().getGameTime() - 5);
				player(server).setItemInHand(InteractionHand.MAIN_HAND, lute);
			});
			ctx.waitTicks(60);
			command(ctx, world, "mocap recording stop");
			command(ctx, world, "mocap recording save melody");
			world.getServer().runOnServer((server) -> player(server).setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY));
			ctx.waitTicks(200); // without the addon, the actor would be this much further into the song

			for (int i = 0; i < 2; i++)
			{
				command(ctx, world, "execute positioned ~ ~ ~3 run mocap playback start_at melody ~ ~ ~");
				ctx.waitTicks(40);
				long serverElapsed = world.getServer().computeOnServer((server) -> elapsed(actor(server), server.overworld().getGameTime()));
				ctx.waitTicks(2);
				long clientElapsed = ctx.computeOnClient((minecraft) -> elapsed(clientActor(minecraft), minecraft.level.getGameTime()));
				// the lute appears at about 20 ticks, 5 ticks into the song, so at 40 ticks it should be about 25 ticks in (client and server ticks can drift a bit)
				// without the addon it would be over 250
				System.out.println("MELODY: actor is " + serverElapsed + " ticks into the song, seen by the client: " + clientElapsed);
				check(serverElapsed >= 10 && serverElapsed <= 70, "actor should be about 25 ticks into the song, got " + serverElapsed);
				check(clientElapsed >= 10 && clientElapsed <= 75, "client should hear the actor about 27 ticks into the song, got " + clientElapsed);
				command(ctx, world, "mocap playback stop_all");
				ctx.waitTicks(3);
			}
		}
		System.out.println("MELODY: test passed");
	}

	private static long elapsed(LivingEntity entity, long now)
	{
		ItemStack stack = entity.getItemInHand(InteractionHand.MAIN_HAND);
		check(stack.getItem() instanceof InstrumentItem, "actor should hold the lute, got " + stack);
		//? if >=1.20.6 {
		Long start = stack.get(InstrumentItem.START_TIME);
		//?} else {
		/*Long start = stack.getTag() != null && stack.getTag().contains(InstrumentItem.TAG_START_TIME) ? stack.getTag().getLong(InstrumentItem.TAG_START_TIME) : null;
		*///?}
		check(start != null, "lute of the actor should play");
		return now - start;
	}

	private static void setStart(ItemStack stack, long start)
	{
		//? if >=1.20.6 {
		stack.set(InstrumentItem.PLAYING, true);
		stack.set(InstrumentItem.START_TIME, start);
		//?} else {
		/*stack.getOrCreateTag().putBoolean(InstrumentItem.TAG_PLAYING, true);
		stack.getOrCreateTag().putLong(InstrumentItem.TAG_START_TIME, start);
		*///?}
	}

	private static LivingEntity clientActor(Minecraft minecraft)
	{
		return minecraft.level.players().stream().filter((p) -> p != minecraft.player).findFirst().orElseThrow(() -> new AssertionError("MELODY FAILED: client sees no actor"));
	}

	private static ServerPlayer actor(MinecraftServer server)
	{
		return player(server).level().players().stream().filter((p) -> p != player(server)).map((p) -> (ServerPlayer)p).findFirst().orElseThrow(() -> new AssertionError("MELODY FAILED: no actor"));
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
		if (!condition) { throw new AssertionError("MELODY FAILED: " + message); }
	}
}
