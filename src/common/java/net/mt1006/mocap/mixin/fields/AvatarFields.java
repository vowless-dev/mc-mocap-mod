package net.mt1006.mocap.mixin.fields;

import net.minecraft.network.syncher.EntityDataAccessor;
//? if >=1.21.10 {
import net.minecraft.world.entity.Avatar;
//?} elif <1.21.10 {
/*import net.minecraft.world.entity.player.Player;
*///?}
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

//? if >=1.21.10 {
@Mixin(Avatar.class)
//?} elif <1.21.10 {
/*@Mixin(Player.class)
*///?}
public interface AvatarFields
{
	@Accessor static @Nullable EntityDataAccessor<Byte> getDATA_PLAYER_MODE_CUSTOMISATION() { return null; }
}
