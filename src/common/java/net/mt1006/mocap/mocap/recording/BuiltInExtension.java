package net.mt1006.mocap.mocap.recording;

import net.mt1006.mocap.api.impl.extenstion.Extensions;
import net.mt1006.mocap.api.v1.extension.MocapExtension;
import net.mt1006.mocap.mocap.actions.*;

/**
 * Actions that don't exist in the original version of this mod. They are stored as an optional extension,
 * so recordings still can be played by the original version, just without them.
 */
public class BuiltInExtension
{
	private static final String ID = "mocap_extras";
	private static final short VERSION = 1;

	public static void register()
	{
		MocapExtension extension = Extensions.registerExtension(ID, VERSION, false);
		if (extension == null) { throw new RuntimeException("Failed to register built-in extension!"); }

		extension.registerAction(0, (reader, data) -> new ActorMessage(reader));
		extension.registerAction(1, (reader, data) -> Leave.INSTANCE);
		extension.registerStateAction(2, (reader, data) -> new ItemCounts(reader), ItemCounts::fromEntity);
		extension.registerAction(3, (reader, data) -> new Explosion(reader));
		extension.registerAction(4, (reader, data) -> new Voice(reader));
		extension.registerAction(5, (reader, data) -> new PickUpItem(reader));
		extension.registerAction(6, (reader, data) -> SwingWithoutHit.INSTANCE);
		extension.registerAction(7, (reader, data) -> new BlockData(reader));
		extension.registerAction(8, (reader, data) -> new EntityData(reader));
		extension.registerStateAction(9, (reader, data) -> new PlayerScale(reader), PlayerScale::fromEntity);
	}
}
