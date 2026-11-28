package io.github.emberbocor.secondchancetrader.mixin;

import java.util.Objects;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import io.github.emberbocor.secondchancetrader.lost.DeathDropOwner;
import io.github.emberbocor.secondchancetrader.lost.DeathDrops;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin implements DeathDropOwner {
    @Unique
    @Nullable
    private UUID secondchancetrader$owner;

    @Unique
    private boolean secondchancetrader$hadContainer;

    @Shadow
    public abstract ItemStack getItem();

    @Override
    @Nullable
    public UUID secondchancetrader$getOwner() {
        return secondchancetrader$owner;
    }

    @Override
    public void secondchancetrader$setOwner(@Nullable UUID owner) {
        secondchancetrader$owner = owner;
    }

    // Contents spilled by a destroyed shulker box or bundle that was a death drop belong to the same player.
    @Inject(method = "<init>(Lnet/minecraft/world/level/Level;DDDLnet/minecraft/world/item/ItemStack;DDD)V", at = @At("RETURN"))
    private void secondchancetrader$markSpilledContents(Level level, double x, double y, double z, ItemStack stack,
            double deltaX, double deltaY, double deltaZ, CallbackInfo ci) {
        UUID owner = DeathDrops.spillOwner();
        if (owner != null) {
            secondchancetrader$owner = owner;
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("RETURN"))
    private void secondchancetrader$saveOwner(CompoundTag tag, CallbackInfo ci) {
        if (secondchancetrader$owner != null) {
            tag.putUUID(DeathDrops.OWNER_KEY, secondchancetrader$owner);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("RETURN"))
    private void secondchancetrader$loadOwner(CompoundTag tag, CallbackInfo ci) {
        secondchancetrader$owner = tag.hasUUID(DeathDrops.OWNER_KEY) ? tag.getUUID(DeathDrops.OWNER_KEY) : null;
    }

    // Stacks only merge when they belong to the same player, or both to nobody.
    @Inject(method = "tryToMerge", at = @At("HEAD"), cancellable = true)
    private void secondchancetrader$mergeSameOwner(ItemEntity other, CallbackInfo ci) {
        if (!Objects.equals(secondchancetrader$owner, ((DeathDropOwner) other).secondchancetrader$getOwner())) {
            ci.cancel();
        }
    }

    // In tick, only the age check removes an item that still holds a stack (vanilla age 6000; NeoForge and Forge
    // lifespan after their item expire event); the other removals there are for empty stacks.
    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/ItemEntity;discard()V"))
    private void secondchancetrader$despawn(CallbackInfo ci) {
        if (!getItem().isEmpty()) {
            DeathDrops.despawned((ItemEntity) (Object) this);
        }
    }

    // Whether the stack had a container component before ItemStack#onDestroyed: vanilla BlockItem sets an empty one
    // on every block item it destroys.
    @Inject(method = "hurt", at = @At("HEAD"))
    private void secondchancetrader$beforeHurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        secondchancetrader$hadContainer = getItem().has(DataComponents.CONTAINER);
    }

    // Health reached 0. Containers have already spilled their contents (ItemStack#onDestroyed).
    @Inject(method = "hurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/ItemEntity;discard()V"))
    private void secondchancetrader$destroyed(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        DeathDrops.destroyed((ItemEntity) (Object) this, source, secondchancetrader$hadContainer);
    }
}
