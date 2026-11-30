package io.github.emberbocor.secondchancetrader.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import io.github.emberbocor.secondchancetrader.lost.DeathDrops;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    // LivingEntity#drop adds or captures the returned item after it is created.
    @Inject(method = "createItemStackToDrop", at = @At("RETURN"))
    private void secondchancetrader$markDeathDrop(ItemStack stack, boolean dropAround, boolean includeThrowerName,
            CallbackInfoReturnable<ItemEntity> cir) {
        if ((Object) this instanceof Player player) {
            DeathDrops.markDrop(player, cir.getReturnValue());
        }
    }
}
