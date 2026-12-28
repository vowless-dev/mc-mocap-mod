package net.vowless.mocapcpm.test;

import com.tom.cpl.gui.UI;
import com.tom.cpm.common.ServerHandler;
import com.tom.cpm.shared.MinecraftClientAccess;
import com.tom.cpm.shared.config.ConfigKeys;
import com.tom.cpm.shared.config.ModConfig;
import com.tom.cpm.shared.config.PlayerData;
import com.tom.cpm.shared.definition.ModelDefinitionLoader;
import com.tom.cpm.shared.editor.Editor;
import com.tom.cpm.shared.editor.Exporter;
import com.tom.cpm.shared.io.ModelFile;
import com.tom.cpm.shared.util.ScalingOptions;
//? if >=1.21.4 {
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
//?} elif <1.21.4 {
/*import net.vowless.mocapcpm.test.harness.FabricClientGameTest;
import net.vowless.mocapcpm.test.harness.ClientGameTestContext;
import net.vowless.mocapcpm.test.harness.TestSingleplayerContext;
*///?}
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.io.File;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/** Changes model, scale and gesture of the player while recording. Set CPM_PROJECT to use a project from the editor of CPM. */
public class CpmTest implements FabricClientGameTest
{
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
			byte[] model = exportModel(ctx);
			System.out.println("CPM: model has " + model.length + " bytes");
			byte[] savedModel = {1, 2, 3};
			byte[] gesture = {0, 5, 1};

			world.getServer().runOnServer((server) -> // it's disabled by default
					ModConfig.getWorldConfig().getEntry(ConfigKeys.SCALING_SETTINGS).getEntry("entity").setBoolean(ConfigKeys.ENABLED, true));
			command(ctx, world, "mocap settings recording start_instantly true");
			command(ctx, world, "mocap recording start");
			//? if >=1.21.4 {
			ctx.waitTicks(20);
			//?} elif <1.21.4 {
			/*ctx.waitTicks(50); // the client may be behind the server
			*///?}
			world.getServer().runOnServer((server) ->
			{
				ServerPlayer player = player(server);
				ServerHandler.netHandler.setSkin(player, model, false);
			});
			ctx.waitTicks(20); // clients reset the rest after loading a new model
			world.getServer().runOnServer((server) ->
			{
				ServerPlayer player = player(server);
				data(player).gestureData = gesture;
				data(player).rescale(ServerHandler.netHandler, player, Map.of(ScalingOptions.ENTITY, 1.5f), null);
				System.out.println("CPM: scale of the player " + data(player).scale);
			});
			//? if >=1.21.4 {
			ctx.waitTicks(20);
			//?} elif <1.21.4 {
			/*ctx.waitTicks(60);
			*///?}
			command(ctx, world, "mocap recording stop");
			command(ctx, world, "mocap recording save cpm");
			world.getServer().runOnServer((server) -> // the player goes back to normal and has a saved model
			{
				ServerPlayer player = player(server);
				data(player).resetScale(ServerHandler.netHandler, player);
				data(player).setModel(savedModel, false, true);
				data(player).save(ServerHandler.netHandler.getID(player));
			});

			for (int i = 0; i < 2; i++)
			{
				command(ctx, world, "execute positioned ~ ~ ~3 run mocap playback start_at cpm ~ ~ ~");
				ctx.waitTicks(5);
				check(model(world) == null, "actor shouldn't have the model at first");
				//? if >=1.21.4 {
				ctx.waitTicks(45);
				//?} elif <1.21.4 {
				/*ctx.waitTicks(75);
				*///?}
				System.out.println("CPM: actor has model " + (model(world) != null ? model(world).length : -1));
				check(Arrays.equals(model(world), model), "actor should have the recorded model");
				check(world.getServer().computeOnServer((server) -> Arrays.equals(data(actor(server)).gestureData, gesture)), "actor should have the recorded gesture");
				float scale = world.getServer().computeOnServer((server) -> actor(server).getScale());
				//? if >=1.20.6 {
				check(Math.abs(scale - 1.5f) < 0.01f, "actor should be scaled, got " + scale);
				//?}
				check(Arrays.equals(visibleModel(ctx), model), "other players should receive the model of the actor");
				System.out.println("CPM: scale " + scale + ", model loaded: " + loadError(ctx));
				ctx.takeScreenshot("cpm");
				command(ctx, world, "mocap playback stop_all");
				ctx.waitTicks(3);
			}

			check(world.getServer().computeOnServer((server) ->
			{
				PlayerData loaded = new PlayerData();
				loaded.load(ServerHandler.netHandler.getID(player(server)));
				return Arrays.equals(loaded.data, savedModel);
			}), "saved model of the real player shouldn't change");
		}
		System.out.println("CPM: test passed");
	}

	private static byte[] exportModel(ClientGameTestContext ctx)
	{
		UI ui = (UI)Proxy.newProxyInstance(CpmTest.class.getClassLoader(), new Class<?>[]{UI.class}, (proxy, method, args) ->
		{
			if (method.getName().equals("executeLater")) { ((Runnable)args[0]).run(); }
			else if (method.getName().equals("onGuiException")) { throw new RuntimeException((String)args[0], (Throwable)args[1]); }
			else if (method.getName().startsWith("display")) { System.out.println("CPM: message " + Arrays.toString(args)); }
			else if (method.getReturnType() == String.class) { return String.valueOf(args[0]); }
			return null;
		});

		Editor editor = ctx.computeOnClient((minecraft) ->
		{
			Editor e = new Editor();
			e.setUI(ui);
			e.loadDefaultPlayerModel();
			return e;
		});
		String project = System.getenv("CPM_PROJECT");
		if (project != null)
		{
			CompletableFuture<Void> future = ctx.computeOnClient((minecraft) -> editor.load(new File(project)));
			ctx.waitFor((minecraft) -> future.isDone(), 200);
			future.join();
		}
		check(ctx.computeOnClient((minecraft) -> Exporter.exportTempModel(editor, ui)), "model should be exported");
		return ctx.computeOnClient((minecraft) ->
		{
			File[] files = new File(minecraft.gameDirectory, "player_models").listFiles((dir, name) -> name.endsWith(".cpmmodel"));
			try
			{
				ModelFile file = ModelFile.load(files[0]);
				file.registerLocalCache(MinecraftClientAccess.get().getDefinitionLoader());
				return file.getDataBlock();
			}
			catch (Exception e) { throw new RuntimeException(e); }
		});
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static byte[] visibleModel(ClientGameTestContext ctx)
	{
		return ctx.computeOnClient((minecraft) -> ((ModelDefinitionLoader)MinecraftClientAccess.get().getDefinitionLoader()).getModel(
				minecraft.level.players().stream().filter((p) -> p != minecraft.player).findFirst().orElseThrow().getGameProfile()));
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static String loadError(ClientGameTestContext ctx)
	{
		return ctx.computeOnClient((minecraft) ->
		{
			var player = ((ModelDefinitionLoader)MinecraftClientAccess.get().getDefinitionLoader()).loadPlayer(
					minecraft.level.players().stream().filter((p) -> p != minecraft.player).findFirst().orElseThrow().getGameProfile(), ModelDefinitionLoader.PLAYER_UNIQUE);
			var definition = player.getModelDefinition0();
			return definition != null ? String.valueOf(definition.getResolveState()) : "none";
		});
	}

	private static byte[] model(TestSingleplayerContext world)
	{
		return world.getServer().computeOnServer((server) -> data(actor(server)) != null ? data(actor(server)).data : null);
	}

	private static PlayerData data(ServerPlayer player)
	{
		return ServerHandler.netHandler.getSNetH(player).cpm$getEncodedModelData();
	}

	private static ServerPlayer actor(MinecraftServer server)
	{
		return player(server).level().players().stream().filter((p) -> p != player(server)).map((p) -> (ServerPlayer)p).findFirst().orElseThrow(() -> new AssertionError("CPM FAILED: no actor"));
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
		if (!condition) { throw new AssertionError("CPM FAILED: " + message); }
	}
}
