package net.vowless.mocapwoodwalkers.test;

//? if >=1.21.8 {
import dev.tocraft.remorphed.network.NetworkHandler;
import dev.tocraft.walkers.api.variant.ShapeType;
//?} elif <1.21.8 {
/*import tocraft.remorphed.network.NetworkHandler;
import tocraft.walkers.api.variant.ShapeType;
*///?}

/** Separate class, because Remorphed is optional. */
public class RemorphedRequest
{
	public static void send(ShapeType<?> type)
	{
		NetworkHandler.sendSwap2ndShapeRequest(type);
	}
}
