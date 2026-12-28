package net.mt1006.mocap.mixin.fields;

//? if >=1.21.11 {
import net.minecraft.world.entity.animal.equine.Horse;
//?} elif <1.21.11 {
/*import net.minecraft.world.entity.animal.horse.Horse;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Horse.class)
public interface HorseFields
{
	@Invoker void callSetTypeVariant(int val);
	@Invoker int callGetTypeVariant();
}
