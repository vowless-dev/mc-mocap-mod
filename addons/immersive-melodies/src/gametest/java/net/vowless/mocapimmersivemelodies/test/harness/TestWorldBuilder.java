package net.vowless.mocapimmersivemelodies.test.harness;

//? if >=1.20.4 {
import net.minecraft.client.gui.screens.TitleScreen;
//?}
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
//? if =1.21.11 {
/*import net.minecraft.world.level.gamerules.GameRules;
*///?} elif <1.21.11 {
/*import net.minecraft.world.level.GameRules;
*///?}
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

import java.util.function.Consumer;

public class TestWorldBuilder
{
	public static class Settings
	{
		private boolean allowCommands = false;

		public void setAllowCommands(boolean val)
		{
			allowCommands = val;
		}
	}

	private static int worldCounter = 0;
	private final ClientGameTestContext context;
	private final Settings settings = new Settings();

	TestWorldBuilder(ClientGameTestContext context)
	{
		this.context = context;
	}

	public TestWorldBuilder adjustSettings(Consumer<Settings> consumer)
	{
		consumer.accept(settings);
		return this;
	}

	public TestSingleplayerContext create()
	{
		String name = "test_" + System.currentTimeMillis() + "_" + worldCounter++;
		//? if >=26.1 {
		LevelSettings levelSettings = new LevelSettings(name, GameType.CREATIVE,
				new LevelSettings.DifficultySettings(Difficulty.EASY, false, false), settings.allowCommands, WorldDataConfiguration.DEFAULT);
		//?} elif <1.21.3 {
		/*LevelSettings levelSettings = new LevelSettings(name, GameType.CREATIVE, false, Difficulty.EASY,
				settings.allowCommands, new GameRules(), WorldDataConfiguration.DEFAULT);
		*///?} elif >=1.21.3 && <26.1 {
		/*LevelSettings levelSettings = new LevelSettings(name, GameType.CREATIVE, false, Difficulty.EASY,
				settings.allowCommands, new GameRules(WorldDataConfiguration.DEFAULT.enabledFeatures()), WorldDataConfiguration.DEFAULT);
		*///?}

		context.executeOnClient((minecraft) -> minecraft.createWorldOpenFlows().createFreshLevel(name, levelSettings, new WorldOptions(1, false, false),
				//? if >=26.2 {
				(registries) -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
				new TitleScreen()));
		context.waitFor((minecraft) -> minecraft.level != null && minecraft.player != null && minecraft.gui.screen() == null, 2400);
				//?} elif <1.20.4 {
				/*(registries) -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions()));
		context.waitFor((minecraft) -> minecraft.level != null && minecraft.player != null && minecraft.screen == null, 2400);
				*///?} elif >=1.20.4 && <1.21.3 {
				/*(registries) -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
				new TitleScreen()));
		context.waitFor((minecraft) -> minecraft.level != null && minecraft.player != null && minecraft.screen == null, 2400);
				*///?} elif >=1.21.3 && <26.2 {
				/*WorldPresets::createFlatWorldDimensions,
				new TitleScreen()));
		context.waitFor((minecraft) -> minecraft.level != null && minecraft.player != null && minecraft.screen == null, 2400);
				*///?}
		return new TestSingleplayerContext(context);
	}
}
