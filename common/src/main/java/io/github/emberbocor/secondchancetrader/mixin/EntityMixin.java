package io.github.emberbocor.secondchancetrader.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import io.github.emberbocor.secondchancetrader.lost.DeathDrops;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;

@Mixin(Entity.class)
public abstract class EntityMixin {
    // 64 blocks below the bottom of the world; ItemEntity does not override this.
    @Inject(method = "onBelowWorld", at = @At("HEAD"))
    private void secondchancetrader$fellIntoVoid(CallbackInfo ci) {
        if ((Object) this instanceof ItemEntity item) {
            DeathDrops.fellIntoVoid(item);
        }
    }
}
