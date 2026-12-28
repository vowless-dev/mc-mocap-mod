package net.mt1006.mocap.mocap.recording;

import net.minecraft.server.level.ServerPlayer;
import net.mt1006.mocap.api.v1.io.CommandInfo;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

public class RecordingSource
{
	private static final RecordingSource DEFAULT = new RecordingSource(null, "+mc", false);
	public final @Nullable ServerPlayer player;
	public final String name;
	public final boolean isAPI;

	private RecordingSource(@Nullable ServerPlayer player, String name, boolean isAPI)
	{
		this.player = player;
		this.name = name;
		this.isAPI = isAPI;
	}

	public static RecordingSource forCommand(CommandInfo info)
	{
		ServerPlayer sourcePlayer = info.getSourcePlayer();
		return sourcePlayer != null ? new RecordingSource(sourcePlayer, sourcePlayer.getName().getString(), false) : DEFAULT;
	}

	public static RecordingSource forAPI(String name)
	{
		return new RecordingSource(null, String.format(Locale.ROOT, "+%s", name), true);
	}
}
