package net.mt1006.mocap.mixin.fields;

//? if >=1.21.11 {
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
//?} elif <1.21.11 {
/*import net.minecraft.world.entity.projectile.AbstractArrow;
*///?}
import org.spongepowered.asm.mixin.Mixin;
//? if >=1.21.3 {
import org.spongepowered.asm.mixin.gen.Invoker;
//?} elif <1.21.3 {
/*import org.spongepowered.asm.mixin.gen.Accessor;
*///?}

@Mixin(AbstractArrow.class)
public interface AbstractArrowFields
{
	//? if >=1.21.3 {
	@Invoker boolean callIsInGround();
	@Invoker void callSetInGround(boolean val);
	//?} elif <1.21.3 {
	/*@Accessor boolean getInGround();
	@Accessor void setInGround(boolean val);
	*///?}
}
