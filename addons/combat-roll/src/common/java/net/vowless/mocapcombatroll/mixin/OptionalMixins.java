package net.vowless.mocapcombatroll.mixin;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/** Mocap Plus contains this addon, so the other mod may be missing: then none of the mixins of the addon are applied. */
public class OptionalMixins implements IMixinConfigPlugin
{
	//? if >=1.21.1 {
	private static final String[] MODS = {"combat_roll"};
	//?} elif <1.21.1 {
	/*private static final String[] MODS = {"combatroll"};
	*///?}
	private boolean modsLoaded = true;

	@Override public void onLoad(String mixinPackage)
	{
		for (String mod : MODS) { modsLoaded &= isLoaded(mod); }
	}

	@Override public boolean shouldApplyMixin(String targetClassName, String mixinClassName)
	{
		return modsLoaded;
	}

	/** Asks the mod loader that is there, without depending on one. */
	private static boolean isLoaded(String mod)
	{
		try
		{
			Object loader = Class.forName("net.fabricmc.loader.api.FabricLoader").getMethod("getInstance").invoke(null);
			return (Boolean)loader.getClass().getMethod("isModLoaded", String.class).invoke(loader, mod);
		}
		catch (ReflectiveOperationException ignored) {}
		for (String list : new String[]{"net.neoforged.fml.loading.LoadingModList", "net.minecraftforge.fml.loading.LoadingModList"})
		{
			try
			{
				Object mods = Class.forName(list).getMethod("get").invoke(null);
				return mods.getClass().getMethod("getModFileById", String.class).invoke(mods, mod) != null;
			}
			catch (ReflectiveOperationException ignored) {}
		}
		return true;
	}

	@Override public String getRefMapperConfig() { return null; }
	@Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
	@Override public List<String> getMixins() { return null; }
	@Override public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
	@Override public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
