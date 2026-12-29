//? if >=1.21.11 {
package net.vowless.mocapcreate;

import com.zurrtum.create.content.trains.entity.CarriageContraptionEntity;
import net.minecraft.world.entity.Entity;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Create Fly sends the place of a carriage only every few ticks and clients don't move it in between, so a player standing
 * on a moving train is behind it on the server and would be recorded falling off. Trains near recorded players are sent every tick.
 */
public class TrainSync
{
	private static final long KEEP_MS = 1000;
	private static final double RANGE = 8.0;
	private static final Map<UUID, Long> trains = new ConcurrentHashMap<>();

	/** Called for every recorded entity in every tick. */
	public static void mark(Entity entity)
	{
		long until = System.currentTimeMillis() + KEEP_MS;
		for (CarriageContraptionEntity carriage : entity.level().getEntitiesOfClass(CarriageContraptionEntity.class, entity.getBoundingBox().inflate(RANGE)))
		{
			if (carriage.getCarriage() != null && carriage.getCarriage().train != null) { trains.put(carriage.getCarriage().train.id, until); }
		}
	}

	public static boolean syncEveryTick(UUID train)
	{
		Long until = trains.get(train);
		if (until == null) { return false; }
		if (until < System.currentTimeMillis()) { trains.remove(train); return false; }
		return true;
	}
}
//?}
