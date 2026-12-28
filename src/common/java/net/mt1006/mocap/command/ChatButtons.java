package net.mt1006.mocap.command;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.mt1006.mocap.utils.Utils;

import java.util.List;

/** Clickable parts of chat messages. */
public class ChatButtons
{
	/** Executes command when clicked. */
	public static MutableComponent run(String text, String command, Object... args)
	{
		//? if >=1.21.5 {
		return create(Utils.getTranslatableComponent(null, text, args), new ClickEvent.RunCommand(command), command);
		//?} elif <1.21.5 {
		/*return create(Utils.getTranslatableComponent(null, text, args), new ClickEvent(ClickEvent.Action.RUN_COMMAND, command), command);
		*///?}
	}

	/** Puts command into the chat box, so it can be completed or changed. */
	public static MutableComponent suggest(String text, String command, Object... args)
	{
		//? if >=1.21.5 {
		return create(Utils.getTranslatableComponent(null, text, args), new ClickEvent.SuggestCommand(command), command);
		//?} elif <1.21.5 {
		/*return create(Utils.getTranslatableComponent(null, text, args), new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, command), command);
		*///?}
	}

	private static MutableComponent create(Component text, ClickEvent clickEvent, String command)
	{
		Style style = Style.EMPTY.withColor(ChatFormatting.AQUA).withClickEvent(clickEvent)
				//? if >=1.21.5 {
				.withHoverEvent(new HoverEvent.ShowText(Component.literal(command)));
				//?} elif <1.21.5 {
				/*.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(command)));
				*///?}
		return Component.literal("[").append(text).append("]").setStyle(style);
	}

	/** List of names of recordings or scenes, clicking on a name starts writing command that plays it. */
	public static Component playableList(List<String> names)
	{
		MutableComponent list = Component.empty();
		for (String name : names)
		{
			String command = "/mocap playback start " + name;
			list.append(" ").append(Component.literal(name).setStyle(Style.EMPTY
					//? if >=1.21.5 {
					.withClickEvent(new ClickEvent.SuggestCommand(command)).withHoverEvent(new HoverEvent.ShowText(Component.literal(command)))));
					//?} elif <1.21.5 {
					/*.withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, command)).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(command)))));
					*///?}
		}
		return list;
	}
}
