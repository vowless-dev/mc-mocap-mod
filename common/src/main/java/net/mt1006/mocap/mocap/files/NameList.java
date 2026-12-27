package net.mt1006.mocap.mocap.files;

import net.mt1006.mocap.api.v1.io.CommandOutput;
import net.mt1006.mocap.mocap.playing.modifiers.PlaybackModifiers;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.util.*;

/** Text file with one player name per line. Names repeat only after all of them were used, also across separate playbacks. */
public class NameList
{
	private static final Map<String, NameList> loaded = new HashMap<>(); // so the next playback continues with the remaining names
	private final long lastModified;
	private final List<String> names;
	private final List<String> remaining = new ArrayList<>();

	private NameList(List<String> names, long lastModified)
	{
		this.names = List.copyOf(names);
		this.lastModified = lastModified;
	}

	/** @param path name of the list with prefix */
	public static @Nullable NameList load(String path)
	{
		String name = path.substring(Files.NAME_LIST_PREFIX.length());
		if (Files.nameListDirectory == null || !Files.check(CommandOutput.DUMMY, name)) { return null; }
		File file = new File(Files.nameListDirectory, name + Files.NAME_LIST_EXTENSION);
		NameList previous = loaded.get(file.getAbsolutePath());
		if (previous != null && previous.lastModified == file.lastModified()) { return previous; }
		try
		{
			List<String> names = java.nio.file.Files.readAllLines(file.toPath()).stream()
					.map((line) -> line.replace("\uFEFF", "").trim())
					.filter((line) -> !line.isEmpty() && !isList(line) && PlaybackModifiers.checkIfProperPlayerName(CommandOutput.DUMMY, line)).distinct().toList();
			NameList list = names.isEmpty() ? null : new NameList(names, file.lastModified());
			if (list != null) { loaded.put(file.getAbsolutePath(), list); } else { loaded.remove(file.getAbsolutePath()); }
			return list;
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
