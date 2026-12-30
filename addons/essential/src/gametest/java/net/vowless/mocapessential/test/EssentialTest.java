package net.vowless.mocapessential.test;

//? if >=1.21.4 {
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
//?}
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
//? if >=1.21.1 {
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
//?} elif <1.21.1 {
/*import net.minecraft.network.protocol.game.ServerboundCustomPayloadPacket;
*///?}
import net.vowless.mocapessential.client.ActorOutfits;
import net.vowless.mocapessential.network.OutfitPayload;
//? if <1.21.4 {
/*import net.vowless.mocapessential.test.harness.ClientGameTestContext;
import net.vowless.mocapessential.test.harness.FabricClientGameTest;
import net.vowless.mocapessential.test.harness.TestSingleplayerContext;
*///?}

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * There is no Essential account in tests, so the player has no cosmetics. The test sends made-up outfits like the client part would
 * and checks that actors get them at the recorded time. Real cosmetics have to be looked at by a person.
 */
public class EssentialTest implements FabricClientGameTest
{
	private static final String HAT = "{\"HAT\":{\"id\":\"TEST_HAT\",\"settings\":\"[]\"}}";
	private static final String EMOTE = "{\"HAT\":{\"id\":\"TEST_HAT\",\"settings\":\"[]\"},\"EMOTE\":{\"id\":\"TEST_WAVE\",\"settings\":\"[]\"}}";
	private static final String EMOTE_AGAIN = "{\"HAT\":{\"id\":\"TEST_HAT\",\"settings\":\"[]\"},\"EMOTE\":{\"id\":\"TEST_WAVE\",\"settings\":\"[]\"},\"_restarts\":1}";
	private ClientGameTestContext ctx;

	@Override public void runTest(ClientGameTestContext ctx)
	{
		this.ctx = ctx;
		ctx.runOnClient((minecraft) -> minecraft.options.pauseOnLostFocus = false);
		System.out.println("ESSENTIAL: Essential loaded: " + (EssentialTest.class.getClassLoader().getResource("gg/essential/Essential.class") != null));
		try (TestSingleplayerContext world = ctx.worldBuilder().adjustSettings((state) -> state.setAllowCommands(true)).create())
		{
			ctx.waitTicks(100);
			warmUp();
			record();
			for (int i = 0; i < 2; i++) { testPlayback(); }
			testSetting();
		}
		System.out.println("ESSENTIAL: test passed");
	}

	/** The first recording and playback stop the server for a moment. */
	private void warmUp()
	{
		command("mocap settings recording start_instantly true");
		command("mocap recording start");
		ctx.waitTicks(40);
		command("mocap recording stop");
		command("mocap recording save warm_up");
		command("mocap playback start_at warm_up 0 -60 3");
		waitForActor();
		ctx.waitFor((minecraft) -> actors(minecraft).isEmpty(), 200);
	}

	/** Hat from the start, an emote from second 2 to 4 that is started again at 3, nothing in the last second. */
	private void record()
	{
		send(HAT);
		waitServerTicks(5);
		command("mocap recording start");
		waitServerTicks(40);
		send(EMOTE);
		waitServerTicks(20);
		send(EMOTE_AGAIN);
		waitServerTicks(20);
		send(HAT);
		waitServerTicks(20);
		send("");
		waitServerTicks(20);
		command("mocap recording stop");
		command("mocap recording save outfit");
		waitServerTicks(5);
	}

	private void testPlayback()
	{
		command("mocap playback start_at outfit 0 -60 3");
		UUID actor = waitForActor();
		List<String> seen = new ArrayList<>();
		List<Integer> ticks = new ArrayList<>();
		for (int i = 0; i < 200 && ctx.computeOnClient((minecraft) -> actors(minecraft).contains(actor)); i++)
		{
			String outfit = ActorOutfits.get(actor);
			if (outfit != null && (seen.isEmpty() || !seen.get(seen.size() - 1).equals(outfit)))
			{
				seen.add(outfit);
				ticks.add(i);
			}
			ctx.waitTicks(1);
		}
		System.out.println("ESSENTIAL: actor had " + seen.size() + " outfits at ticks " + ticks);
		check(seen.equals(List.of(HAT, EMOTE, EMOTE_AGAIN, HAT, "")), "actor should have hat, emote, emote again, hat, nothing, got " + seen);
		int emote = ticks.get(2) - ticks.get(1), again = ticks.get(3) - ticks.get(2), hat = ticks.get(4) - ticks.get(3);
		check(Math.abs(emote - 20) <= 6 && Math.abs(again - 20) <= 6 && Math.abs(hat - 20) <= 6,
				"emote should be started again after 20 ticks and stop 20 ticks later, then the hat stays for 20, got " + emote + ", " + again + " and " + hat);
		ctx.waitTicks(5);
	}

	private void testSetting()
	{
		command("mocap settings addons essential show_cosmetics false");
		command("mocap playback start_at outfit 0 -60 3");
		UUID actor = waitForActor();
		ctx.waitTicks(50);
		String outfit = ActorOutfits.get(actor);
		check(outfit == null || outfit.isEmpty(), "actor shouldn't have cosmetics with the setting off, got " + outfit);
		command("mocap playback stop_all");
		command("mocap settings addons essential show_cosmetics true");
	}

	/** The recording counts ticks of the server, which can fall behind the client on loaders where they don't run in lockstep. */
	private void waitServerTicks(int ticks)
	{
		int start = ctx.computeOnClient((minecraft) -> minecraft.getSingleplayerServer().getTickCount());
		ctx.waitFor((minecraft) -> minecraft.getSingleplayerServer().getTickCount() >= start + ticks, ticks * 10 + 100);
	}

	private void send(String outfit)
	{
		if (ActorOutfits.testSender != null) { ctx.runOnClient((minecraft) -> ActorOutfits.testSender.accept(new OutfitPayload(outfit))); return; }
		//? if >=1.21.1 {
		ctx.runOnClient((minecraft) -> minecraft.getConnection().send(new ServerboundCustomPayloadPacket(new OutfitPayload(outfit))));
		//?} elif <1.21.1 {
		/*ctx.runOnClient((minecraft) ->
		{
			net.minecraft.network.FriendlyByteBuf buf = new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
			new OutfitPayload(outfit).write(buf);
			minecraft.getConnection().send(new ServerboundCustomPayloadPacket(OutfitPayload.ID, buf));
		});
		*///?}
	}

	private void command(String command)
	{
		ctx.runOnClient((minecraft) -> minecraft.player.connection.sendCommand(command));
		ctx.waitTicks(2);
	}

	private static List<UUID> actors(Minecraft minecraft)
	{
		return minecraft.level.players().stream().filter((player) -> player != minecraft.player).map(AbstractClientPlayer::getUUID).toList();
	}

	private UUID waitForActor()
	{
		ctx.waitFor((minecraft) -> !actors(minecraft).isEmpty(), 200);
		return ctx.computeOnClient((minecraft) -> actors(minecraft).get(0));
	}

	private static void check(boolean condition, String message)
	{
		if (!condition) { throw new AssertionError("ESSENTIAL FAILED: " + message); }
	}
}
