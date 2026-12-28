package net.vowless.mocapcombatroll;

//? if >=1.21.1 {
import net.combat_roll.network.Packets;
//?} elif <1.20.4 {
/*import net.minecraft.network.FriendlyByteBuf;
*///?} elif =1.20.4 {
/*import net.combatroll.network.Packets;
*///?}
import net.minecraft.server.level.ServerPlayer;
import net.mt1006.mocap.api.v1.MocapAPI;
import net.mt1006.mocap.api.v1.extension.MocapExtension;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Records rolls of Combat Roll and plays them for actors. */
public class MocapCombatRoll
{
	public static final String MOD_ID = "mocap_combat_roll";
	//? if >=1.20.4 {
	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	//?} elif <1.20.4 {
	/*public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	*///?}
	private static @Nullable MocapExtension extension = null;

	public static void init()
	{
		MocapAPI.executeAfterInit(() ->
		{
			extension = MocapAPI.registerExtension(MOD_ID, (short)1);
			if (extension == null) { LOGGER.error("Failed to register mocap extension!"); }
			else { extension.registerAction(0, (reader, data) -> new RollAction(reader)); }
		});
	}

	//? if >=1.20.4 {
	/** Called on the network or the server thread, for every attack of a real player. */
	public static void onRollPublish(Packets.RollPublish packet, ServerPlayer player)
	//?} elif <1.20.4 {
	/*/^* Called on the network thread, for every roll of a real player. ^/
	public static void onRollPublish(FriendlyByteBuf buffer, ServerPlayer player)
	*///?}
	{
		if (extension == null || !extension.isRecordingActive()) { return; }
		//? if <1.20.4 {
		/*byte[] data = new byte[buffer.readableBytes()];
		buffer.getBytes(buffer.readerIndex(), data); // doesn't move the reader
		*///?}
		player.level().getServer().execute(() -> extension.findRecordingByRecordedPlayer(player)
				//? if >=1.21.1 {
				.forEach((recording) -> recording.addAction(new RollAction(packet, player.registryAccess()))));
				//?} elif <1.20.4 {
				/*.forEach((recording) -> recording.addAction(new RollAction(data))));
				*///?} elif =1.20.4 {
				/*.forEach((recording) -> recording.addAction(new RollAction(packet))));
				*///?}
	}
}
