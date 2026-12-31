package net.vowless.mocapplayeranimator.test;

import dev.kosmx.playerAnim.api.layered.AnimationStack;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.util.Pair;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.vowless.mocapplayeranimator.test.harness.ClientGameTestContext;
import net.vowless.mocapplayeranimator.test.harness.FabricClientGameTest;
import net.vowless.mocapplayeranimator.test.harness.TestSingleplayerContext;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

/** Like a mod would, the test plays an animation of the registry on the player while recording. The actor has to play it for the client. */
public class PlayerAnimatorTest implements FabricClientGameTest
{
	@Override public void runTest(ClientGameTestContext ctx)
	{
		ctx.runOnClient((minecraft) -> minecraft.options.pauseOnLostFocus = false);
		try (TestSingleplayerContext world = ctx.worldBuilder().adjustSettings((state) -> state.setAllowCommands(true)).create())
		{
			ctx.waitTicks(100);
			ResourceLocation id = ctx.computeOnClient((minecraft) -> PlayerAnimationRegistry.getAnimations().keySet().stream()
					.filter((key) -> key.getPath().contains("mocap_test_wave")).findFirst().orElse(null));
			System.out.println("ANIM: test animation " + id + ", registry has " + ctx.computeOnClient((minecraft) -> PlayerAnimationRegistry.getAnimations().size()));
			check(id != null, "the test animation should be in the registry");

			command(ctx, world, "mocap settings recording start_instantly true");
			command(ctx, world, "mocap recording start");
			ctx.waitTicks(20);
			ModifierLayer<IAnimation> layer = new ModifierLayer<>();
			ctx.runOnClient((minecraft) ->
			{
				PlayerAnimationAccess.getPlayerAnimLayer(minecraft.player).addAnimLayer(1000, layer);
				layer.setAnimation(new KeyframeAnimationPlayer((KeyframeAnimation)(Object)PlayerAnimationRegistry.getAnimation(id)));
			});
			ctx.waitTicks(60);
			ctx.runOnClient((minecraft) -> layer.setAnimation(null));
			ctx.waitTicks(40);
			command(ctx, world, "mocap recording stop");
			command(ctx, world, "mocap recording save anim");

			command(ctx, world, "execute positioned ~ ~ ~3 run mocap playback start_at anim ~ ~ ~");
			boolean started = false, stopped = false;
			for (int tick = 0; tick < 140 && !stopped; tick++)
			{
				boolean playing = ctx.computeOnClient((minecraft) -> actorPlays(minecraft, id));
				if (playing && !started) { started = true; System.out.println("ANIM: actor started the animation at tick " + tick); }
				if (!playing && started) { stopped = true; System.out.println("ANIM: actor stopped the animation at tick " + tick); }
				ctx.waitTick();
			}
			check(started, "the client should see the actor play the recorded animation");
			check(stopped, "the actor should stop the animation like the player did");
			command(ctx, world, "mocap playback stop_all");
			ctx.waitTicks(3);
		}
		System.out.println("ANIM: test passed");
	}

	private static boolean actorPlays(Minecraft minecraft, ResourceLocation id)
	{
		AbstractClientPlayer actor = (AbstractClientPlayer)minecraft.level.players().stream().filter((p) -> p != minecraft.player).findFirst().orElse(null);
		if (actor == null) { return false; }
		try
		{
			AnimationStack stack = PlayerAnimationAccess.getPlayerAnimLayer(actor);
			Field field = AnimationStack.class.getDeclaredField("layers");
			field.setAccessible(true);
			@SuppressWarnings("unchecked") List<Pair<Integer, IAnimation>> layers = (List<Pair<Integer, IAnimation>>)field.get(stack);
			Object wanted = PlayerAnimationRegistry.getAnimation(id);
			for (Pair<Integer, IAnimation> layer : layers)
			{
				IAnimation animation = layer.getRight();
				while (animation instanceof ModifierLayer<?> modifierLayer) { animation = modifierLayer.getAnimation(); }
				if (animation instanceof KeyframeAnimationPlayer player && player.isActive() && player.getData() == wanted) { return true; }
			}
			return false;
		}
		catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
	}

	private static void command(ClientGameTestContext ctx, TestSingleplayerContext world, String command)
	{
		world.getServer().runOnServer((server) -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "execute as @a[limit=1] at @s run " + command));
		ctx.waitTick();
	}

	private static void check(boolean condition, String message)
	{
		if (!condition) { throw new AssertionError("ANIM FAILED: " + message); }
	}
}
