package net.vowless.mocapbackpack.test;

//? if >=1.21.11 {
import com.tiviacz.travelersbackpack.attachment.AttachmentUtils;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
//?} elif <1.21.4 {
/*import com.tiviacz.travelersbackpack.component.ComponentUtils;
import net.vowless.mocapbackpack.test.harness.FabricClientGameTest;
import net.vowless.mocapbackpack.test.harness.ClientGameTestContext;
import net.vowless.mocapbackpack.test.harness.TestSingleplayerContext;
*///?} elif >=1.21.4 && <1.21.11 {
/*import com.tiviacz.travelersbackpack.component.ComponentUtils;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
*///?}
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.vowless.mocapbackpack.BackpackAccessFabric;

/** Puts on a backpack and takes it off while recording. */
public class BackpackTest implements FabricClientGameTest
{
	private static final BackpackAccessFabric ACCESS = new BackpackAccessFabric();

	@Override public void runTest(ClientGameTestContext ctx)
	{
		ctx.runOnClient((minecraft) -> minecraft.options.pauseOnLostFocus = false);
		try (TestSingleplayerContext world = ctx.worldBuilder().adjustSettings((state) -> state.setAllowCommands(true)).create())
		{
			//? if >=26.2 {
			world.getConnection().waitForChunksRender();
			//?} elif <1.21.4 {
			/*ctx.waitTicks(100);
			*///?} elif >=1.21.4 && <26.1 {
			/*world.getClientWorld().waitForChunksRender();
			*///?} elif =26.1 {
			/*world.getClientLevel().waitForChunksRender();
			*///?}
			command(ctx, world, "mocap settings recording start_instantly true");
			command(ctx, world, "mocap recording start");
			//? if >=1.21.11 {
			ctx.waitTicks(20);
			world.getServer().runOnServer((server) -> AttachmentUtils.equipBackpack(player(server), backpack()));
			//?} elif <1.21.4 {
			/*ctx.waitTicks(50); // the client may be behind the server
			world.getServer().runOnServer((server) -> ComponentUtils.equipBackpack(player(server), backpack()));
			*///?} elif >=1.21.4 && <1.21.11 {
			/*ctx.waitTicks(20);
			world.getServer().runOnServer((server) -> ComponentUtils.equipBackpack(player(server), backpack()));
			*///?}
			ctx.waitTicks(3);
			System.out.println("TB: recorded player wears " + worn(world, false));
			check(worn(world, false).contains("travelersbackpack:"), "player should wear the backpack");
			//? if >=1.21.4 {
			ctx.waitTicks(37);
			//?} elif <1.21.4 {
			/*ctx.waitTicks(60);
			*///?}
			world.getServer().runOnServer((server) -> ACCESS.set(player(server), ItemStack.EMPTY));
			//? if >=1.21.4 {
			ctx.waitTicks(20);
			//?} elif <1.21.4 {
			/*ctx.waitTicks(60);
			*///?}
			command(ctx, world, "mocap recording stop");
			command(ctx, world, "mocap recording save backpack");

			for (int i = 0; i < 2; i++)
			{
				command(ctx, world, "mocap playback start_at backpack ~ ~ ~3");
				ctx.waitTicks(5);
				check(worn(world, true).isEmpty(), "actor shouldn't wear the backpack at first, wears " + worn(world, true));
				//? if >=1.21.4 {
				ctx.waitTicks(25);
				//?} elif <1.21.4 {
				/*ctx.waitTicks(50);
				*///?}
				String visible = visible(ctx);
				System.out.println("TB: actor wears " + worn(world, true) + ", players see " + visible);
				check(worn(world, true).equals(id()), "actor should wear the recorded backpack");
				check(visible.equals(id()), "players should see the backpack of the actor");
				check(worn(world, false).isEmpty(), "real player shouldn't wear anything");
				ctx.takeScreenshot("backpack");
				//? if >=1.21.4 {
				ctx.waitTicks(40);
				//?} elif <1.21.4 {
				/*ctx.waitTicks(70);
				*///?}
				check(worn(world, true).isEmpty() && visible(ctx).isEmpty(), "actor should take off the backpack, wears " + worn(world, true) + ", visible " + visible(ctx));
				command(ctx, world, "mocap playback stop_all");
				ctx.waitTicks(3);
			}
		}
		System.out.println("TB: test passed");
	}

	private static ItemStack backpack()
	{
		return new ItemStack(BuiltInRegistries.ITEM.stream().filter((item) -> BuiltInRegistries.ITEM.getKey(item).toString().equals(id())).findFirst().orElseThrow());
	}

	private static String id()
	{
		return "travelersbackpack:cow";
	}

	private static String name(ItemStack itemStack)
	{
		return itemStack.isEmpty() ? "" : BuiltInRegistries.ITEM.getKey(itemStack.getItem()).toString();
	}

	private static String worn(TestSingleplayerContext world, boolean actor)
	{
		return world.getServer().computeOnServer((server) ->
		{
			ServerPlayer real = player(server);
			Player player = actor ? real.level().players().stream().filter((p) -> p != real).findFirst().orElseThrow() : real;
			return name(ACCESS.get(player));
		});
	}

	private static String visible(ClientGameTestContext ctx)
	{
		return ctx.computeOnClient((minecraft) -> minecraft.level.players().stream().filter((p) -> p != minecraft.player).map((p) -> name(ACCESS.get(p))).findFirst().orElse("no actor"));
	}

	private static ServerPlayer player(MinecraftServer server)
	{
		return server.getPlayerList().getPlayers().get(0);
	}

	private static void command(ClientGameTestContext ctx, TestSingleplayerContext world, String command)
	{
		//? if >=1.21.4 {
		world.getServer().runCommand("execute as @a[limit=1] at @s run " + command);
		//?} elif <1.21.4 {
		/*world.getServer().runOnServer((server) -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "execute as @a[limit=1] at @s run " + command));
		*///?}
		ctx.waitTick();
	}

	private static void check(boolean condition, String message)
	{
		if (!condition) { throw new AssertionError("TB FAILED: " + message); }
	}
}
