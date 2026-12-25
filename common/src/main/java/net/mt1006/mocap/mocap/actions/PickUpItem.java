package net.mt1006.mocap.mocap.actions;

import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.world.entity.Entity;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.mocap.settings.Settings;

/** Only the animation - picked up entity is removed by {@link EntityUpdate}. */
public class PickUpItem implements MocapAction
{
	private final int entityId;
	private final int count;

	public PickUpItem(int entityId, int count)
	{
		this.entityId = entityId;
		this.count = count;
	}

	public PickUpItem(Reader reader)
	{
		entityId = reader.readInt();
		count = reader.readInt();
	}

	@Override public void write(Writer writer, MocapRecordingData data)
	{
		writer.addInt(entityId);
		writer.addInt(count);
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (!Settings.PICKUP_ANIMATION.val || !ctx.hasEntity(entityId)) { return Result.IGNORED; }
		Entity actor = ctx.getMainEntity();
		if (!ctx.setContextEntity(entityId)) { return Result.IGNORED; }

		Entity entity = ctx.getEntity();
		ctx.setMainContextEntity();
		ctx.broadcast(new ClientboundTakeItemEntityPacket(entity.getId(), actor.getId(), count));
		return Result.OK;
	}
}
