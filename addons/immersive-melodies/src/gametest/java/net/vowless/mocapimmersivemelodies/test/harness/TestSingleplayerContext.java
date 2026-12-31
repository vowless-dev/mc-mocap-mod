package net.vowless.mocapimmersivemelodies.test.harness;

//? if <1.20.6 {
/*import net.minecraft.client.gui.screens.GenericDirtMessageScreen;
*///?} elif >=1.20.6 && <1.21.8 {
/*import net.minecraft.client.gui.screens.GenericMessageScreen;
*///?}
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

import java.util.function.Consumer;
import java.util.function.Function;

public class TestSingleplayerContext implements AutoCloseable
{
	private final ClientGameTestContext context;

	TestSingleplayerContext(ClientGameTestContext context)
	{
		this.context = context;
	}

	public TestSingleplayerContext getServer()
	{
		return this;
	}

	public TestSingleplayerContext getClientWorld()
	{
		return this;
	}

	public void waitForChunksRender()
	{
		context.waitTicks(40);
	}

	private MinecraftServer server()
	{
		return context.computeOnClient((minecraft) -> minecraft.getSingleplayerServer());
	}

	public <T> T computeOnServer(Function<MinecraftServer, T> function)
	{
		MinecraftServer server = server();
		return ClientGameTestContext.join(server.submit(() -> function.apply(server)));
	}

	public void runOnServer(Consumer<MinecraftServer> action)
	{
		MinecraftServer server = server();
		ClientGameTestContext.join(server.submit(() -> action.accept(server)));
	}

	@Override public void close()
	{
		context.runOnClient((minecraft) ->
		{
			//? if >=26.2 {
			minecraft.level.disconnect(Component.translatable("menu.savingLevel"));
			minecraft.disconnectWithSavingScreen();
			minecraft.gui.setScreen(new TitleScreen());
			//?} elif <1.20.2 {
			/*minecraft.level.disconnect();
			minecraft.clearLevel(new GenericDirtMessageScreen(Component.translatable("menu.savingLevel")));
			minecraft.setScreen(new TitleScreen());
			*///?} elif >=1.20.2 && <1.20.6 {
			/*minecraft.level.disconnect();
			minecraft.disconnect(new GenericDirtMessageScreen(Component.translatable("menu.savingLevel")));
			minecraft.setScreen(new TitleScreen());
			*///?} elif >=1.20.6 && <1.21.8 {
			/*minecraft.level.disconnect();
			minecraft.disconnect(new GenericMessageScreen(Component.translatable("menu.savingLevel")));
			minecraft.setScreen(new TitleScreen());
			*///?} elif >=1.21.8 && <26.2 {
			/*minecraft.level.disconnect(Component.translatable("menu.savingLevel"));
			minecraft.disconnectWithSavingScreen();
			minecraft.setScreen(new TitleScreen());
			*///?}
		});
		context.waitTicks(10);
	}
}
