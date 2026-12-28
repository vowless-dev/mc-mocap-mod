package net.mt1006.mocap.mixin.fields;

//? if >=1.21.11 {
import net.minecraft.world.entity.animal.equine.Llama;
//?} elif <1.21.11 {
/*import net.minecraft.world.entity.animal.horse.Llama;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Llama.class)
public interface LlamaFields
{
	@Invoker
	void callSetVariant(Llama.Variant variant);
}
