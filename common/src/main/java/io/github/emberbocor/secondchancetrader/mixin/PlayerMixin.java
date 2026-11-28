package io.github.emberbocor.secondchancetrader.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import io.github.emberbocor.secondchancetrader.lost.DeathDrops;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@Mixin(Player.class)
public abstract class PlayerMixin {
    // The item entity is marked before it enters the world: ServerPlayer adds it after this returns, and NeoForge
    // and Forge capture it for their living drops event first.
    @Inject(method = "drop(Lnet/minecraft/world/item/ItemStack;ZZ)Lnet/minecraft/world/entity/item/ItemEntity;", at = @At("RETURN"))
    private void secondchancetrader$markDeathDrop(ItemStack stack, boolean dropAround, boolean includeThrowerName,
            CallbackInfoReturnable<ItemEntity> cir) {
        DeathDrops.markDrop((Player) (Object) this, cir.getReturnValue());
    }
}
