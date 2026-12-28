package net.mt1006.mocap.utils;

//? if <1.21.5 {
/*import com.mojang.brigadier.StringReader;
*///?}
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.events.PlayerConnectionEvent;
import org.jetbrains.annotations.Nullable;
//? if >=1.21.5 {

import java.net.URI;
import java.net.URISyntaxException;

//?} elif <1.21.5 {
/*
*///?}
public class Utils
{
	public static void exception(Exception exception, String str)
	{
		MocapMod.LOGGER.error(str);
		exception.printStackTrace();
	}

	public static void sendMessage(@Nullable Player player, String component, Object... args)
	{
		if (player == null) { return; }
		//? if <1.21.3 || >=26.1 {
		player.sendSystemMessage(getTranslatableComponent(player, component, args));
		//?} elif >=1.21.3 && <26.1 {
		/*player.displayClientMessage(getTranslatableComponent(player, component, args), false);
		*///?}
	}

	public static void sendComponent(@Nullable Player player, Component component)
	{
		if (player == null) { return; }
		//? if <1.21.3 || >=26.1 {
		player.sendSystemMessage(component);
		//?} elif >=1.21.3 && <26.1 {
		/*player.displayClientMessage(component, false);
		*///?}
	}

	public static String stringFromComponent(String component, Object... args)
	{
		return Component.translatable("mocap." + component, args).getString();
	}

	public static MutableComponent getTranslatableComponent(@Nullable Entity entity, String component, Object... args)
	{
		String key = "mocap." + component;
		return supportsTranslatable(entity)
				? Component.translatable(key, args)
				: Component.literal(Component.translatable(key, args).getString());
	}

	public static MutableComponent getSuggestCommandComponent(String toSuggest, MutableComponent component)
	{
		//? if >=1.21.5 {
		return component.setStyle(Style.EMPTY.withClickEvent(new ClickEvent.SuggestCommand(toSuggest)));
		//?} elif <1.21.5 {
		/*return component.setStyle(Style.EMPTY.withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, toSuggest)));
		*///?}
	}

	public static MutableComponent getOpenUrlComponent(String url, MutableComponent component)
	{
		//? if >=1.21.5 {
		try { return component.setStyle(Style.EMPTY.withClickEvent(new ClickEvent.OpenUrl(new URI(url)))); }
		catch (URISyntaxException e) { return component; }
		//?} elif <1.21.5 {
		/*return component.setStyle(Style.EMPTY.withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, url)));
		*///?}
	}

	public static CompoundTag nbtFromString(String nbtString) throws CommandSyntaxException
	{
		//? if >=1.21.5 {
		return TagParser.parseCompoundFully(nbtString);
		//?} elif <1.21.5 {
		/*return new TagParser(new StringReader(nbtString)).readStruct();
		*///?}
	}

	/** Allows entity to be hurt (or killed) immediately, even if it was already hurt a moment ago. */
	public static void resetDamageCooldown(Entity entity)
	{
		//? if >=26.3 {
		if (entity instanceof LivingEntity livingEntity) { livingEntity.damageCooldownTime = 0; }
		//?} elif <26.3 {
		/*if (entity instanceof LivingEntity livingEntity) { livingEntity.invulnerableTime = 0; }
		*///?}
	}

	private static boolean supportsTranslatable(@Nullable Entity entity)
	{
		return entity instanceof ServerPlayer && PlayerConnectionEvent.players.contains((ServerPlayer)entity);
	}
}
