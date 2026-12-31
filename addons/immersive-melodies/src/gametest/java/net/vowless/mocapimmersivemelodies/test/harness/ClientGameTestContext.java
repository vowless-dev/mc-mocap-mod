package net.vowless.mocapimmersivemelodies.test.harness;

//? if <1.21.4 {
/*import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.KeyMapping;
*///?} elif =1.21.4 {
/*import com.mojang.blaze3d.platform.NativeImage;
*///?}
import net.minecraft.client.Minecraft;
//? if <1.21.4 {
/*import net.minecraft.client.Options;
*///?}
import net.minecraft.client.Screenshot;
//? if <1.21.4 {
/*import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
*///?}
import net.minecraft.client.gui.screens.Screen;
//? if <1.21.4 {
/*import net.minecraft.network.chat.contents.TranslatableContents;
*///?}
import net.minecraft.server.MinecraftServer;
//? if <1.21.4 {
/*import org.lwjgl.glfw.GLFW;
*///?}

import java.io.File;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class ClientGameTestContext
{
	private static final Object TICK_LOCK = new Object();
	private static long ticks = 0;
	private static int screenshotCounter = 0;
	//? if <1.21.4 {
	/*private final Input input = new Input();
	*///?}

	static void onClientTick()
	{
		synchronized (TICK_LOCK)
		{
			ticks++;
			TICK_LOCK.notifyAll();
		}
	}

	static <T> T join(CompletableFuture<T> future)
	{
		try { return future.join(); }
		catch (CompletionException e)
		{
			if (e.getCause() instanceof AssertionError error) { throw new AssertionError(error.getMessage(), error); }
			throw e;
		}
	}

	public TestWorldBuilder worldBuilder()
	{
		return new TestWorldBuilder(this);
	//? if <1.21.4 {
	/*}

	public Input getInput()
	{
		return input;
	*///?}
	}

	public void waitTick()
	{
		waitTicks(1);
	}

	/** Both the client and the server have to execute at least given number of ticks. */
	public void waitTicks(int count)
	{
		MinecraftServer server = Minecraft.getInstance().getSingleplayerServer();
		int serverTarget = server != null ? server.getTickCount() + count : 0;

		synchronized (TICK_LOCK)
		{
			long target = ticks + count;
			while (ticks < target)
			{
				try { TICK_LOCK.wait(); }
				catch (InterruptedException e) { throw new RuntimeException(e); }
			}
		}
		if (server != null) { waitForServer(server, serverTarget); }
	}

	private static void waitForServer(MinecraftServer server, int target)
	{
		while (server.getTickCount() < target && server.isRunning())
		{
			try { Thread.sleep(5); }
			catch (InterruptedException e) { throw new RuntimeException(e); }
		}
	}

	public void waitFor(Predicate<Minecraft> predicate, int timeout)
	{
		for (int i = 0; i < timeout; i++)
		{
			if (computeOnClient(predicate::test)) { return; }
			waitTick();
		}
		throw new AssertionError("Timed out waiting for predicate");
	}

	public void waitForScreen(Class<? extends Screen> screen)
	{
		//? if >=26.2 {
		waitFor((minecraft) -> screen.isInstance(minecraft.gui.screen()), 200);
		//?} elif <26.2 {
		/*waitFor((minecraft) -> screen.isInstance(minecraft.screen), 200);
		*///?}
	}

	public void setScreen(Supplier<Screen> screen)
	{
		//? if >=26.2 {
		runOnClient((minecraft) -> minecraft.gui.setScreen(screen.get()));
		//?} elif <26.2 {
		/*runOnClient((minecraft) -> minecraft.setScreen(screen.get()));
		*///?}
	}

	public void runOnClient(Consumer<Minecraft> action)
	{
		Minecraft minecraft = Minecraft.getInstance();
		join(minecraft.submit(() -> action.accept(minecraft)));
	}

	public <T> T computeOnClient(Function<Minecraft, T> function)
	{
		Minecraft minecraft = Minecraft.getInstance();
		return join(minecraft.submit(() -> function.apply(minecraft)));
	}

	void executeOnClient(Consumer<Minecraft> action)
	{
		Minecraft minecraft = Minecraft.getInstance();
		minecraft.execute(() -> action.accept(minecraft));
	}

	public void takeScreenshot(String name)
	{
		runOnClient((minecraft) ->
		{
			File directory = new File(minecraft.gameDirectory, "screenshots");
			directory.mkdirs();
			//? if >=26.2 {
			File file = new File(directory, String.format("%04d_%s.png", screenshotCounter++, name));
			Screenshot.takeScreenshot(minecraft.gameRenderer.mainRenderTarget(), (image) ->
			//?} elif <1.21.5 {
			/*try (NativeImage image = Screenshot.takeScreenshot(minecraft.getMainRenderTarget()))
			*///?} elif >=1.21.5 && <26.2 {
			/*File file = new File(directory, String.format("%04d_%s.png", screenshotCounter++, name));
			Screenshot.takeScreenshot(minecraft.getMainRenderTarget(), (image) ->
			*///?}
			{
				//? if >=1.21.5 {
				try (image) { image.writeToFile(file); }
				catch (IOException e) { throw new RuntimeException(e); }
			});
		});
				//?} elif <1.21.1 || =1.21.3 {
				/*image.writeToFile(new File(directory, String.format("%04d_%s.png", screenshotCounter++, name)));
			}
			catch (IOException e) { throw new RuntimeException(e); }
		});
	}

	public void clickScreenButton(String translationKey)
	{
		boolean clicked = computeOnClient((minecraft) ->
		{
			if (minecraft.screen == null) { return false; }
			for (GuiEventListener element : minecraft.screen.children())
			{
				if (element instanceof AbstractButton button && button.active && button.getMessage().getContents() instanceof TranslatableContents contents
						&& contents.getKey().equals(translationKey))
				{
					button.onPress();
					return true;
				}
			}
			return false;
		});
		if (!clicked) { throw new AssertionError("Could not find button: " + translationKey); }
	}

	public class Input
	{
		private double cursorX = 0.0, cursorY = 0.0, heldX = 0.0, heldY = 0.0;

		private InputConstants.Key getKey(Function<Options, KeyMapping> function)
		{
			return computeOnClient((minecraft) -> InputConstants.getKey(function.apply(minecraft.options).saveString()));
		}

		public void pressKey(int key)
		{
			runOnClient((minecraft) ->
			{
				long window = minecraft.getWindow().getWindow();
				minecraft.keyboardHandler.keyPress(window, key, 0, GLFW.GLFW_PRESS, 0);
				minecraft.keyboardHandler.keyPress(window, key, 0, GLFW.GLFW_RELEASE, 0);
			});
			waitTick();
		}

		public void pressKey(Function<Options, KeyMapping> function)
		{
			InputConstants.Key key = getKey(function);
			runOnClient((minecraft) -> KeyMapping.click(key));
			waitTick();
		}

		/^* Mappings are changed directly, because more than one can use the same key. ^/
		public void holdKey(Function<Options, KeyMapping> function)
		{
			runOnClient((minecraft) -> function.apply(minecraft.options).setDown(true));
		}

		public void releaseKey(Function<Options, KeyMapping> function)
		{
			runOnClient((minecraft) -> function.apply(minecraft.options).setDown(false));
		}

		public void holdKeyFor(Function<Options, KeyMapping> function, int ticks)
		{
			InputConstants.Key key = getKey(function);
			runOnClient((minecraft) -> KeyMapping.set(key, true));
			waitTicks(ticks);
			runOnClient((minecraft) -> KeyMapping.set(key, false));
		}

		public void typeChars(String text)
		{
			runOnClient((minecraft) -> text.chars().forEach((ch) -> minecraft.screen.charTyped((char)ch, 0)));
			waitTick();
		}

		public void setCursorPos(double x, double y)
		{
			cursorX = x;
			cursorY = y;
		}

		/^* It's only used for the left button. ^/
		public void holdMouse(int button)
		{
			heldX = cursorX;
			heldY = cursorY;
			runOnClient((minecraft) ->
			{
				double scale = minecraft.getWindow().getGuiScale();
				minecraft.screen.mouseClicked(cursorX / scale, cursorY / scale, 0);
				minecraft.screen.setDragging(true);
			});
		}

		public void releaseMouse(int button)
		{
			runOnClient((minecraft) ->
			{
				double scale = minecraft.getWindow().getGuiScale();
				minecraft.screen.mouseDragged(cursorX / scale, cursorY / scale, 0, (cursorX - heldX) / scale, (cursorY - heldY) / scale);
				minecraft.screen.mouseReleased(cursorX / scale, cursorY / scale, 0);
			});
		}

		public void pressMouse(int button)
		{
			runOnClient((minecraft) ->
			{
				double scale = minecraft.getWindow().getGuiScale();
				minecraft.screen.mouseClicked(cursorX / scale, cursorY / scale, 0);
				if (minecraft.screen != null) minecraft.screen.mouseReleased(cursorX / scale, cursorY / scale, 0);
			});
			waitTick();
		}
				*///?} elif =1.21.1 {
				/*image.writeToFile(new File(directory, String.format("%04d_%s.png", screenshotCounter++, name)));
			}
			catch (IOException e) { throw new RuntimeException(e); }
		});
	}

	public void clickScreenButton(String translationKey)
	{
		boolean clicked = computeOnClient((minecraft) ->
		{
			if (minecraft.screen == null) { return false; }
			for (GuiEventListener element : minecraft.screen.children())
			{
				if (element instanceof AbstractButton button && button.active && button.getMessage().getContents() instanceof TranslatableContents contents
						&& contents.getKey().equals(translationKey))
				{
					button.onPress();
					return true;
				}
			}
			return false;
		});
		if (!clicked) { throw new AssertionError("Could not find button: " + translationKey); }
	}

	public class Input
	{
		private double cursorX = 0.0, cursorY = 0.0, heldX = 0.0, heldY = 0.0;

		private InputConstants.Key getKey(Function<Options, KeyMapping> function)
		{
			return computeOnClient((minecraft) -> InputConstants.getKey(function.apply(minecraft.options).saveString()));
		}

		public void pressKey(int key)
		{
			runOnClient((minecraft) ->
			{
				long window = minecraft.getWindow().getWindow();
				minecraft.keyboardHandler.keyPress(window, key, 0, GLFW.GLFW_PRESS, 0);
				minecraft.keyboardHandler.keyPress(window, key, 0, GLFW.GLFW_RELEASE, 0);
			});
			waitTick();
		}

		public void pressKey(Function<Options, KeyMapping> function)
		{
			InputConstants.Key key = getKey(function);
			runOnClient((minecraft) -> KeyMapping.click(key));
			waitTick();
		}

		public void holdKeyFor(Function<Options, KeyMapping> function, int ticks)
		{
			InputConstants.Key key = getKey(function);
			runOnClient((minecraft) -> KeyMapping.set(key, true));
			waitTicks(ticks);
			runOnClient((minecraft) -> KeyMapping.set(key, false));
		}

		public void typeChars(String text)
		{
			runOnClient((minecraft) -> text.chars().forEach((ch) -> minecraft.screen.charTyped((char)ch, 0)));
			waitTick();
		}

		public void setCursorPos(double x, double y)
		{
			cursorX = x;
			cursorY = y;
		}

		/^* It's only used for the left button. ^/
		public void holdMouse(int button)
		{
			heldX = cursorX;
			heldY = cursorY;
			runOnClient((minecraft) ->
			{
				double scale = minecraft.getWindow().getGuiScale();
				minecraft.screen.mouseClicked(cursorX / scale, cursorY / scale, 0);
				minecraft.screen.setDragging(true);
			});
		}

		public void releaseMouse(int button)
		{
			runOnClient((minecraft) ->
			{
				double scale = minecraft.getWindow().getGuiScale();
				minecraft.screen.mouseDragged(cursorX / scale, cursorY / scale, 0, (cursorX - heldX) / scale, (cursorY - heldY) / scale);
				minecraft.screen.mouseReleased(cursorX / scale, cursorY / scale, 0);
			});
		}

		public void pressMouse(int button)
		{
			runOnClient((minecraft) ->
			{
				double scale = minecraft.getWindow().getGuiScale();
				minecraft.screen.mouseClicked(cursorX / scale, cursorY / scale, 0);
				minecraft.screen.mouseReleased(cursorX / scale, cursorY / scale, 0);
			});
			waitTick();
		}
				*///?} elif =1.21.4 {
				/*image.writeToFile(new File(directory, String.format("%04d_%s.png", screenshotCounter++, name)));
			}
			catch (IOException e) { throw new RuntimeException(e); }
		});
				*///?}
	}
}
