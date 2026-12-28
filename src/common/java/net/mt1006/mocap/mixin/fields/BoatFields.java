package net.mt1006.mocap.mixin.fields;

//? if >=1.21.11 {
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
//?} elif <1.21.3 {
/*import net.minecraft.world.entity.vehicle.Boat;
*///?} elif >=1.21.3 && <1.21.11 {
/*import net.minecraft.world.entity.vehicle.AbstractBoat;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

//? if >=1.21.3 {
@Mixin(AbstractBoat.class)
//?} elif <1.21.3 {
/*@Mixin(Boat.class)
*///?}
public interface BoatFields
{
	@Invoker void callSetBubbleTime(int val);
	@Invoker int callGetBubbleTime();
}
