package net.mt1006.mocap.api.v1.modifiers;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.mt1006.mocap.api.v1.io.CommandOutput;
import net.mt1006.mocap.command.io.FullCommandInfo;
import net.mt1006.mocap.mocap.files.SceneFiles;
import net.mt1006.mocap.mocap.playing.modifiers.PlaybackModifiers;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

public interface MocapModifiers
{
	static MocapModifiers empty()
	{
		return PlaybackModifiers.DEFAULT;
	}

	static MocapModifiers playerName(@Nullable String name)
	{
		return PlaybackModifiers.DEFAULT.withPlayerName(name);
	}

	@Nullable String getPlayerName();

	MocapModifiers withPlayerName(@Nullable String name);

	MocapPlayerSkin getPlayerSkin();

	MocapModifiers withPlayerSkin(MocapPlayerSkin skin);

	MocapTransformations getTransformations();

	MocapModifiers withTransformations(MocapTransformations transformations);

	MocapPlayerAsEntity getPlayerAsEntity();

	MocapModifiers withPlayerAsEntity(MocapPlayerAsEntity playerAsEntity);

	MocapTimeModifiers getTimeModifiers();

	MocapModifiers withTimeModifiers(MocapTimeModifiers timeModifiers);

	@Nullable MocapEntityFilter getEntityFilter();

	MocapModifiers withEntityFilter(@Nullable MocapEntityFilter filter);

		boolean getHideNametag();

	MocapModifiers withHideNametag(boolean hideNametag);

	/**
	 * Settings of addons that are different only for this recording or scene, by default there are none.
	 * To read them in an addon use {@code MocapSetting.get(MocapActionContext)}.
	 */
	java.util.Map<String, String> getAddonSettings();

	/** @param value new value, or null to use the setting of the world again */
	MocapModifiers withAddonSetting(String key, @Nullable String value);

	@ApiStatus.Internal
	boolean areDefault();

	@ApiStatus.Internal
	MocapModifiers mergeWithParent(MocapModifiers parent);

	@ApiStatus.Internal
	void save(SceneFiles.Writer writer);

	@ApiStatus.Internal
	void list(CommandOutput out);

	@ApiStatus.Internal
	@Nullable MocapModifiers modify(FullCommandInfo info, String propertyName, int propertyNodePos) throws CommandSyntaxException;
}
