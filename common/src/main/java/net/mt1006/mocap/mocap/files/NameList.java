package net.mt1006.mocap.mocap.files;

import net.mt1006.mocap.api.v1.io.CommandOutput;
import net.mt1006.mocap.mocap.playing.modifiers.PlaybackModifiers;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Text file with one player name per line. Names repeat only after all of them were used. */
public class NameList
{
	private final List<String> names;
	private final List<String> remaining = new ArrayList<>();

	private NameList(List<String> names)
	{
		this.names = List.copyOf(names);
	}

	/** @param path name of the list with prefix */
	public static @Nullable NameList load(String path)
	{
		String name = path.substring(Files.NAME_LIST_PREFIX.length());
		if (Files.nameListDirectory == null || !Files.check(CommandOutput.DUMMY, name)) { return null; }
		try
		{
			List<String> names = java.nio.file.Files.readAllLines(new File(Files.nameListDirectory, name + Files.NAME_LIST_EXTENSION).toPath()).stream()
					.map((line) -> line.replace("\uFEFF", "").trim())
					.filter((line) -> !line.isEmpty() && !isList(line) && PlaybackModifiers.checkIfProperPlayerName(CommandOutput.DUMMY, line)).distinct().toList();
			return names.isEmpty() ? null : new NameList(names);
		}
		catch (IOException e) { return null; }
	}

	public static boolean isList(@Nullable String playerName)
	{
		return playerName != null && playerName.startsWith(Files.NAME_LIST_PREFIX);
	}

	public List<String> getNames()
	{
		return names;
	}

	public String next(Random random)
	{
		if (remaining.isEmpty())
		{
			remaining.addAll(names);
			Collections.shuffle(remaining, random);
		}
		return remaining.remove(remaining.size() - 1);
	}
}
